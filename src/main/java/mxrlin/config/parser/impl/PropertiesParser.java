/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.parser.impl;

import mxrlin.config.error.ChangeableResult;
import mxrlin.config.error.ConvertionException;
import mxrlin.config.error.Error;
import mxrlin.config.error.Result;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.*;
import mxrlin.config.reflection.FieldProperties;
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
    public Result<ObjectNode> parseReader(BufferedReader reader, List<FieldProperties> fieldProperties, NameMaps nameMap) {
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

                if (fieldProperties != null && !fieldProperties.isEmpty()) {
                    ParsedKey leafKey = leaf.toParsedKey();
                    FieldProperties matched = findKeyProperties(fieldProperties, leafKey);

                    if (matched != null && matched.getType() != null) {
                        try {
                            Class<?> targetType = matched.getType();
                            Object convert = ParsedObject.convert(value, targetType);
                            leaf = new ValueNode(leaf.getParent(), leafName, convert);
                            attachNode(root, segments, leaf);
                        } catch (ConvertionException e) {
                            result.addError(new Error(303, "Couldn't convert '" + value + "' to " + matched.getType(), e));
                        }
                    }
                }

            }

            result.setResult(root);
        } catch (IOException e) {
            result.addError(new Error(301, "An error occurred while reading a line from BufferedReader", e));
        }
        return result;
    }

    private FieldProperties findKeyProperties(List<FieldProperties> list, ParsedKey targetKey) {
        for (FieldProperties entry : list) {
            if (targetKey.equals(entry)) {
                return entry;
            }
        }
        return null;
    }
}
