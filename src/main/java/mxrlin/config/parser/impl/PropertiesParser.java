package mxrlin.config.parser.impl;

import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.*;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * For .properties or .env
 */
public class PropertiesParser extends AbstractParser {

    private final String COMMENT_START = "#";
    private final NameMaps DEFAULT_NAME_MAP = NameMaps.DOTCASE;

    @Override
    public ParseResult parseReader(BufferedReader reader, List<ParsedKey> keys, NameMaps nameMap) {
        if(reader == null) return new ParseResult(1, "Reader cannot be null");
        if(nameMap == null) nameMap = DEFAULT_NAME_MAP;

        boolean filterByKeys = keys != null && !keys.isEmpty();
        int toParse = filterByKeys ? keys.size() : -1;
        List<ParsedObject> parsedObjects = new ArrayList<>();
        String line;

        try{
            while((line = reader.readLine()) != null && (toParse < 0 || parsedObjects.size() < toParse)){
                String trimmed = line.trim();
                if(trimmed.isEmpty() || trimmed.startsWith(COMMENT_START)) continue;

                int equalIndex = trimmed.indexOf('=');
                if(equalIndex <= 0) continue;
                String keyMapped = trimmed.substring(0, equalIndex);
                ParsedKey key = new ParsedKey(nameMap.getInstance().toList(keyMapped));

                if(filterByKeys && !keys.contains(key)) continue;

                String value = stripQuotes(trimmed.substring(equalIndex+1).trim());
                parsedObjects.add(new ParsedObject(key, value));
            }

            return new ParseResult(parsedObjects);
        }catch (IOException e){
            return new ParseResult(101, "An error occured while reading a line from BufferedReader", e);
        }
    }

    @Override
    public ParseResult parse(InputStream inputStream) {

        if(inputStream == null) return new ParseResult(1, "InputStream cannot be null");

        Map<String, Object> parsedObjects = new HashMap<>();
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))){

            String line;
            while((line = reader.readLine()) != null){
                String trimmed = line.trim();
                if(trimmed.isEmpty() || trimmed.startsWith(COMMENT_START)) continue;

                int equalsIndex = trimmed.indexOf('=');
                String key = trimmed.substring(0, equalsIndex);

            }

        } catch (IOException e) {
            throw new RuntimeException(e);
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
