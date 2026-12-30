/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.parser.impl.yaml;

import mxrlin.config.error.ChangeableResult;
import mxrlin.config.error.Error;
import mxrlin.config.error.Result;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.AbstractParser;
import mxrlin.config.reflection.FieldProperties;
import mxrlin.config.tree.ConfigNode;
import mxrlin.config.tree.ObjectNode;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class YamlParser extends AbstractParser {

    private static final NameMaps DEFAULT_NAME_MAP = NameMaps.KEBABCASE;

    @Override
    public Result<ObjectNode> parseReader(BufferedReader reader, List<FieldProperties> fieldProperties, NameMaps nameMap) {
        if (reader == null) {
            return new Result<>(new Error(1, "Reader cannot be null"));
        }

        ChangeableResult<ObjectNode> result = new ChangeableResult<>();
        NameMaps effectiveMap = nameMap != null ? nameMap : DEFAULT_NAME_MAP;

        try {
            List<String> lines = readLines(reader);
            if (lines.isEmpty()) {
                result.setResult(new ObjectNode());
                return result;
            }

            YamlLineParser lineParser = new YamlLineParser(lines, effectiveMap, fieldProperties, result);
            ConfigNode parsedRoot = lineParser.parseRoot();

            if (parsedRoot == null) {
                result.setResult(new ObjectNode());
                return result;
            }

            if (!(parsedRoot instanceof ObjectNode rootObject)) {
                result.addError(new Error(
                        39,
                        "Root YAML element must be a mapping",
                        lineParser.getRootLine(),
                        lineParser.getRootColumn()
                ));
                return result;
            }

            result.setResult(rootObject);
            return result;

        } catch (YamlSyntaxException e) {
            return new Result<>(new Error(304, "Invalid YAML syntax: " + e.getMessage(), e, e.getLine(), e.getColumn()));
        } catch (IOException e) {
            return new Result<>(new Error(301, "An error occured while reading from BufferedReader", e));
        }
    }

    private List<String> readLines(BufferedReader reader) throws IOException {
        List<String> lines = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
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
}