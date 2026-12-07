package mxrlin.config.parser.impl;

import mxrlin.config.error.ChangeableResult;
import mxrlin.config.error.ConvertionException;
import mxrlin.config.error.Error;
import mxrlin.config.error.Result;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.*;
import mxrlin.config.tree.ConfigNode;
import mxrlin.config.tree.ObjectNode;
import mxrlin.config.tree.ValueNode;

import java.io.*;
import java.util.List;

/**
 * For .properties or .env
 */
public class PropertiesParser extends AbstractParser {

    private final String COMMENT_START = "#";
    private final NameMaps DEFAULT_NAME_MAP = NameMaps.DOTCASE;

    @Override
    public Result<ObjectNode> parseReader(BufferedReader reader, List<KeyProperties> keyProperties, NameMaps nameMap) {
        if (reader == null) {
            return new Result<>(new Error(1, "Reader cannot be null"));
        }

        ChangeableResult<ObjectNode> result = new ChangeableResult<>();
        NameMaps effectiveMap = nameMap != null ? nameMap : DEFAULT_NAME_MAP;
        ObjectNode root = new ObjectNode();
        String line;

        try {
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith(COMMENT_START)) continue;

                int equalIndex = trimmed.indexOf('=');
                if (equalIndex <= 0) continue;

                String rawKey = trimmed.substring(0, equalIndex).trim();
                String[] segments = effectiveMap.getInstance().toList(rawKey);
                String value = stripQuotes(trimmed.substring(equalIndex + 1).trim());

                String leafName = segments.length > 0 ? segments[segments.length - 1] : rawKey;
                ValueNode leaf = new ValueNode(null, leafName, value);

                attachNode(root, segments, leaf);

                if(keyProperties != null && !keyProperties.isEmpty()){
                    ParsedKey leafKey = leaf.toParsedKey();
                    KeyProperties matched = findKeyProperties(keyProperties, leafKey);
                    if(matched != null && matched.getTargetType() != null){
                        try{
                            Class<?> targetType = matched.getTargetType();
                            Object convert = ParsedObject.convert(value, targetType);
                            leaf = new ValueNode(leaf.getParent(), leafName, convert);
                            attachNode(root, segments, leaf);
                        }catch (ConvertionException e){
                            result.addError(new Error(103, "Couldn't convert '" + value + "' to " + matched.getTargetType()));
                        }
                    }
                }

            }

            result.setResult(root);
        } catch (IOException e) {
            result.addError(new Error(102, "An error occured while reading a line from BufferedReader", e));
        }
        return result;
    }

    private KeyProperties findKeyProperties(List<KeyProperties> list, ParsedKey targetKey) {
        for (KeyProperties entry : list) {
            if (entry != null && targetKey.equals(entry.getKey())) {
                return entry;
            }
        }
        return null;
    }
}
