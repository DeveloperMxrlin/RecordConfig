/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.parser.impl.json;

import mxrlin.config.error.ChangeableResult;
import mxrlin.config.error.Error;
import mxrlin.config.error.Result;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.AbstractParser;
import mxrlin.config.reflection.FieldProperties;
import mxrlin.config.tree.ObjectNode;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

public class JsonParser extends AbstractParser {

    private static final NameMaps DEFAULT_NAME_MAP = NameMaps.CAMELCASE;

    @Override
    public Result<ObjectNode> parseReader(BufferedReader reader, List<FieldProperties> fieldProperties, NameMaps nameMap) {
        if (reader == null) {
            return new Result<>(new Error(1, "Reader cannot be null"));
        }

        ChangeableResult<ObjectNode> result = new ChangeableResult<>();
        NameMaps effectiveMap = nameMap != null ? nameMap : DEFAULT_NAME_MAP;

        try {
            JsonStreamReader jsonReader = new JsonStreamReader(reader, effectiveMap, fieldProperties, result);
            ObjectNode root = jsonReader.parseRootObject();
            result.setResult(root);
            return result;
        } catch (JsonSyntaxException e) {
            return new Result<>(new Error(304, "Invalid JSON syntax: " + e.getMessage(), e, e.getLine(), e.getColumn()));
        } catch (IOException e) {
            return new Result<>(new Error(301, "An error occurred while reading from BufferedReader", e));
        }
    }
}