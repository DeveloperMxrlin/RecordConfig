package mxrlin.config.parser.impl;

import mxrlin.config.error.ConvertionException;
import mxrlin.config.error.Error;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.*;

import java.io.*;
import java.util.List;

/**
 * For .properties or .env
 */
public class PropertiesParser extends AbstractParser {

    private final String COMMENT_START = "#";
    private final NameMaps DEFAULT_NAME_MAP = NameMaps.DOTCASE;

    @Override
    public ParseResult parseReader(BufferedReader reader, List<PreParsedKey> keys, NameMaps nameMap) {
        ParseResult parseResult = new ParseResult();

        if(reader == null) {
            parseResult.addError(new Error(1, "Reader cannot be null"));
            return parseResult;
        }
        if(nameMap == null) nameMap = DEFAULT_NAME_MAP;

        boolean filterByKeys = keys != null && !keys.isEmpty();
        int toParse = filterByKeys ? keys.size() : -1;
        String line;

        try{
            while((line = reader.readLine()) != null && (toParse < 0 || parseResult.getResult().size() < toParse)){

                String trimmed = line.trim();
                if(trimmed.isEmpty() || trimmed.startsWith(COMMENT_START)) continue;

                int equalIndex = trimmed.indexOf('=');
                if(equalIndex <= 0) continue;
                String keyMapped = trimmed.substring(0, equalIndex).trim();
                ParsedKey key = new ParsedKey(nameMap.getInstance().toList(keyMapped));

                if(filterByKeys){
                    PreParsedKey matched = findMatchingKey(keys, key);
                    if(matched == null) continue;
                    key = matched;
                }
                String value = stripQuotes(trimmed.substring(equalIndex+1).trim());

                try{
                    if(key.hasMoreInformation()){
                        parseResult.addObject(key, new ParsedObject(key, value, key.asPreParsedKey().getTargetType()));
                    }else parseResult.addObject(key, new ParsedObject(key, value));
                }catch (ConvertionException e){
                    parseResult.addError(new Error(103, "An error occured while converting value '" + value + "'", e));
                    parseResult.addObject(key, new ParsedObject(key, null));
                }
            }

            return parseResult;
        }catch (IOException e){
            parseResult.addError(new Error(102, "An error occured while reading a line from BufferedReader", e));
            return parseResult;
        }
    }

    private PreParsedKey findMatchingKey(List<PreParsedKey> keys, ParsedKey target) {
        for (PreParsedKey candidate : keys) {
            if (candidate.equals(target)) {
                return candidate;
            }
        }
        return null;
    }

    private String stripQuotes(String raw) {
        if (raw.length() >= 2) {
            char first = raw.charAt(0);
            char last = raw.charAt(raw.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return raw.substring(1, raw.length() - 1);
            }
        }
        return raw;
    }
}
