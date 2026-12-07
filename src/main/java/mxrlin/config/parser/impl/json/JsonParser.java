package mxrlin.config.parser.impl.json;

import mxrlin.config.error.ConvertionException;
import mxrlin.config.error.Error;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.ParseResult;
import mxrlin.config.parser.ParsedKey;
import mxrlin.config.parser.ParsedObject;
import mxrlin.config.parser.PreParsedKey;
import mxrlin.config.parser.impl.AbstractParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonParser extends AbstractParser {

    @Override
    public ParseResult parseReader(BufferedReader reader, List<PreParsedKey> keys, NameMaps nameMap) {
        ParseResult parseResult = new ParseResult();

        if (reader == null) {
            parseResult.addError(new Error(1, "Reader cannot be null"));
            return parseResult;
        }

        boolean filterByKeys = keys != null && !keys.isEmpty();
        int toParse = filterByKeys ? keys.size() : -1;

        try {
            JsonStreamReader jsonReader = new JsonStreamReader(reader);
            Object root = jsonReader.parseDocument();

            if (!(root instanceof Map<?, ?> rootMap)) {
                parseResult.addError(new Error(200, "Root JSON element must be an object"));
                return parseResult;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> objectMap = (Map<String, Object>) rootMap;
            flattenObject(objectMap, new ArrayList<>(), keys, filterByKeys, toParse, parseResult);
            return parseResult;

        } catch (JsonSyntaxException e) {
            parseResult.addError(new Error(201, "Invalid JSON syntax: " + e.getMessage(), e));
            return parseResult;
        } catch (IOException e) {
            parseResult.addError(new Error(102, "An error occured while reading from BufferedReader", e));
            return parseResult;
        }
    }

    private void flattenObject(
            Map<String, Object> currentMap,
            List<String> path,
            List<PreParsedKey> requiredKeys,
            boolean filterByKeys,
            int toParse,
            ParseResult parseResult
    ) {
        for (Map.Entry<String, Object> entry : currentMap.entrySet()) {
            if (filterByKeys && parseResult.getResult().size() >= toParse) {
                return;
            }

            List<String> nextPath = new ArrayList<>(path);
            nextPath.add(entry.getKey());
            Object rawValue = entry.getValue();

            if (rawValue instanceof Map<?, ?> nestedMap) {
                @SuppressWarnings("unchecked")
                Map<String, Object> typedNested = (Map<String, Object>) nestedMap;
                flattenObject(typedNested, nextPath, requiredKeys, filterByKeys, toParse, parseResult);
            } else {
                ParsedKey key = new ParsedKey(nextPath.toArray(new String[0]));

                if (filterByKeys) {
                    PreParsedKey matched = findMatchingKey(requiredKeys, key);
                    if (matched == null) {
                        continue;
                    }
                    key = matched;
                }

                addParsedValue(key, rawValue, parseResult);
            }
        }
    }

    private void addParsedValue(ParsedKey key, Object rawValue, ParseResult parseResult) {
        try {
            if (key.hasMoreInformation()) {
                Class<?> targetType = key.asPreParsedKey().getTargetType();
                Object converted = convertForTargetType(rawValue, targetType);
                parseResult.addObject(key, new ParsedObject(key, converted));
            } else {
                parseResult.addObject(key, new ParsedObject(key, normalizeValue(rawValue)));
            }
        } catch (ConvertionException e) {
            parseResult.addError(new Error(
                    103,
                    "An error occured while converting value '" + rawValue + "' for key '" + key + "'",
                    e
            ));
            parseResult.addObject(key, new ParsedObject(key, null));
        }
    }

    private Object convertForTargetType(Object rawValue, Class<?> targetType) {
        if (targetType == null || targetType == Object.class) {
            return normalizeValue(rawValue);
        }
        if (rawValue == null) {
            return ParsedObject.defaultValueFor(targetType);
        }
        if (targetType.isInstance(rawValue)) {
            return rawValue;
        }
        if (rawValue instanceof List<?> list) {
            String joined = joinListAsString(list);
            return ParsedObject.convert(joined, targetType);
        }
        return ParsedObject.convert(String.valueOf(rawValue), targetType);
    }

    private Object normalizeValue(Object rawValue) {
        if (rawValue instanceof List<?> list) {
            return list.stream().map(this::normalizeValue).toArray();
        }
        return rawValue;
    }

    private String joinListAsString(List<?> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(list.get(i));
        }
        sb.append("]");
        return sb.toString();
    }

    private PreParsedKey findMatchingKey(List<PreParsedKey> keys, ParsedKey target) {
        for (PreParsedKey candidate : keys) {
            if (candidate.equals(target)) {
                return candidate;
            }
        }
        return null;
    }

}
