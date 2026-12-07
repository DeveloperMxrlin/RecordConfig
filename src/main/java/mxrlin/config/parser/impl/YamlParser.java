package mxrlin.config.parser.impl;

import mxrlin.config.error.ConvertionException;
import mxrlin.config.error.Error;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.ParseResult;
import mxrlin.config.parser.ParsedKey;
import mxrlin.config.parser.ParsedObject;
import mxrlin.config.parser.PreParsedKey;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class YamlParser extends AbstractParser {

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
            List<String> lines = readLines(reader);
            if (lines.isEmpty()) {
                return parseResult;
            }

            YamlLineParser lineParser = new YamlLineParser(lines);
            Object root = lineParser.parseRoot();

            if (root == null) {
                return parseResult;
            }

            if (!(root instanceof Map<?, ?> rootMap)) {
                parseResult.addError(new Error(300, "Root YAML element must be a mapping"));
                return parseResult;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> objectMap = (Map<String, Object>) rootMap;
            flattenObject(objectMap, new ArrayList<>(), keys, filterByKeys, toParse, nameMap, parseResult);
            return parseResult;

        } catch (YamlSyntaxException e) {
            parseResult.addError(new Error(301, "Invalid YAML syntax: " + e.getMessage(), e));
            return parseResult;
        } catch (IOException e) {
            parseResult.addError(new Error(102, "An error occured while reading from BufferedReader", e));
            return parseResult;
        }
    }

    private List<String> readLines(BufferedReader reader) throws IOException {
        List<String> lines = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            // Tabs am Zeilenanfang in 2 Spaces normieren, um einfache Einrückungen robust zu halten
            lines.add(normalizeLeadingTabs(line));
        }
        return lines;
    }

    private String normalizeLeadingTabs(String line) {
        int i = 0;
        StringBuilder sb = new StringBuilder();
        while (i < line.length() && line.charAt(i) == '\t') {
            sb.append("  ");
            i++;
        }
        sb.append(line.substring(i));
        return sb.toString();
    }

    private void flattenObject(
            Map<String, Object> currentMap,
            List<String> path,
            List<PreParsedKey> requiredKeys,
            boolean filterByKeys,
            int toParse,
            NameMaps nameMap,
            ParseResult parseResult
    ) {
        for (Map.Entry<String, Object> entry : currentMap.entrySet()) {
            if (filterByKeys && parseResult.getResult().size() >= toParse) {
                return;
            }

            List<String> nextPath = new ArrayList<>(path);
            String rawKey = entry.getKey();
            if (nameMap != null) {
                String[] mappedParts = nameMap.getInstance().toList(rawKey);
                if (mappedParts != null && mappedParts.length > 0) {
                    for (String part : mappedParts) {
                        nextPath.add(part);
                    }
                } else {
                    nextPath.add(rawKey);
                }
            } else {
                nextPath.add(rawKey);
            }

            Object rawValue = entry.getValue();

            if (rawValue instanceof Map<?, ?> nestedMap) {
                @SuppressWarnings("unchecked")
                Map<String, Object> typedNested = (Map<String, Object>) nestedMap;
                flattenObject(typedNested, nextPath, requiredKeys, filterByKeys, toParse, nameMap, parseResult);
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
            return ParsedObject.convert(joinListAsString(list), targetType);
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

    private static class YamlSyntaxException extends RuntimeException {
        public YamlSyntaxException(String message) {
            super(message);
        }
    }

    private static class YamlLineParser {
        private final List<String> lines;
        private int index = 0;

        YamlLineParser(List<String> lines) {
            this.lines = lines;
        }

        Object parseRoot() {
            skipEmptyAndComments();
            if (index >= lines.size()) {
                return null;
            }
            int baseIndent = countIndent(lines.get(index));
            return parseBlock(baseIndent);
        }

        private Object parseBlock(int expectedIndent) {
            skipEmptyAndComments();
            if (index >= lines.size()) {
                return null;
            }

            String current = lines.get(index);
            int indent = countIndent(current);
            if (indent < expectedIndent) {
                return null;
            }

            String content = stripCommentOutsideQuotes(current.substring(indent)).trim();
            if (isSequenceItem(content)) {
                return parseSequence(indent);
            }
            return parseMapping(indent);
        }

        private Map<String, Object> parseMapping(int mappingIndent) {
            Map<String, Object> map = new LinkedHashMap<>();

            while (index < lines.size()) {
                skipEmptyAndComments();
                if (index >= lines.size()) {
                    break;
                }

                String line = lines.get(index);
                int indent = countIndent(line);
                if (indent < mappingIndent) {
                    break;
                }
                if (indent > mappingIndent) {
                    throw new YamlSyntaxException("Unexpected indentation on line " + (index + 1));
                }

                String content = stripCommentOutsideQuotes(line.substring(indent)).trim();
                if (isSequenceItem(content)) {
                    break;
                }

                int colonIdx = findUnquotedColon(content);
                if (colonIdx <= 0) {
                    throw new YamlSyntaxException("Expected 'key: value' on line " + (index + 1) + ": " + content);
                }

                String rawKey = unquote(content.substring(0, colonIdx).trim());
                String rest = content.substring(colonIdx + 1).trim();
                index++;

                if (!rest.isEmpty()) {
                    map.put(rawKey, parseScalar(rest));
                } else {
                    skipEmptyAndComments();
                    if (index < lines.size() && countIndent(lines.get(index)) > mappingIndent) {
                        int childIndent = countIndent(lines.get(index));
                        map.put(rawKey, parseBlock(childIndent));
                    } else {
                        map.put(rawKey, null);
                    }
                }
            }

            return map;
        }

        private List<Object> parseSequence(int seqIndent) {
            List<Object> list = new ArrayList<>();

            while (index < lines.size()) {
                skipEmptyAndComments();
                if (index >= lines.size()) {
                    break;
                }

                String line = lines.get(index);
                int indent = countIndent(line);
                if (indent < seqIndent) {
                    break;
                }
                if (indent != seqIndent) {
                    throw new YamlSyntaxException("Invalid sequence indentation on line " + (index + 1));
                }

                String content = stripCommentOutsideQuotes(line.substring(indent)).trim();
                if (!isSequenceItem(content)) {
                    break;
                }

                String afterDash = content.substring(1).trim();
                index++;

                if (!afterDash.isEmpty()) {
                    list.add(parseScalar(afterDash));
                } else {
                    skipEmptyAndComments();
                    if (index < lines.size() && countIndent(lines.get(index)) > seqIndent) {
                        int childIndent = countIndent(lines.get(index));
                        list.add(parseBlock(childIndent));
                    } else {
                        list.add(null);
                    }
                }
            }

            return list;
        }

        private Object parseScalar(String raw) {
            if ((raw.startsWith("\"") && raw.endsWith("\"") && raw.length() >= 2)
                    || (raw.startsWith("'") && raw.endsWith("'") && raw.length() >= 2)) {
                return unquote(raw);
            }

            if ("null".equalsIgnoreCase(raw) || "~".equals(raw)) {
                return null;
            }
            if ("true".equalsIgnoreCase(raw)) {
                return Boolean.TRUE;
            }
            if ("false".equalsIgnoreCase(raw)) {
                return Boolean.FALSE;
            }

            try {
                if (raw.contains(".") || raw.toLowerCase().contains("e")) {
                    return Double.parseDouble(raw);
                }
                long longVal = Long.parseLong(raw);
                if (longVal >= Integer.MIN_VALUE && longVal <= Integer.MAX_VALUE) {
                    return (int) longVal;
                }
                return longVal;
            } catch (NumberFormatException ignored) {
                return raw;
            }
        }

        private void skipEmptyAndComments() {
            while (index < lines.size()) {
                String trimmed = lines.get(index).trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    index++;
                } else {
                    break;
                }
            }
        }

        private int countIndent(String line) {
            int count = 0;
            while (count < line.length() && line.charAt(count) == ' ') {
                count++;
            }
            return count;
        }

        private boolean isSequenceItem(String trimmedContent) {
            return trimmedContent.equals("-") || trimmedContent.startsWith("- ");
        }

        private int findUnquotedColon(String text) {
            boolean inSingle = false;
            boolean inDouble = false;
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c == '\'' && !inDouble) {
                    inSingle = !inSingle;
                } else if (c == '"' && !inSingle) {
                    inDouble = !inDouble;
                } else if (c == ':' && !inSingle && !inDouble) {
                    if (i + 1 == text.length() || Character.isWhitespace(text.charAt(i + 1))) {
                        return i;
                    }
                }
            }
            return -1;
        }

        private String stripCommentOutsideQuotes(String text) {
            boolean inSingle = false;
            boolean inDouble = false;
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c == '\'' && !inDouble) {
                    inSingle = !inSingle;
                } else if (c == '"' && !inSingle) {
                    inDouble = !inDouble;
                } else if (c == '#' && !inSingle && !inDouble) {
                    if (i == 0 || Character.isWhitespace(text.charAt(i - 1))) {
                        return text.substring(0, i);
                    }
                }
            }
            return text;
        }

        private String unquote(String text) {
            if (text.length() >= 2) {
                char first = text.charAt(0);
                char last = text.charAt(text.length() - 1);
                if (first == '"' && last == '"') {
                    return text.substring(1, text.length() - 1)
                            .replace("\\\"", "\"")
                            .replace("\\\\", "\\")
                            .replace("\\n", "\n")
                            .replace("\\t", "\t");
                }
                if (first == '\'' && last == '\'') {
                    return text.substring(1, text.length() - 1).replace("''", "'");
                }
            }
            return text;
        }
    }
}