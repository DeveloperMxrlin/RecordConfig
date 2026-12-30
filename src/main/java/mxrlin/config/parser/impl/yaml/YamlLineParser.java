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
import mxrlin.config.error.ConvertionException;
import mxrlin.config.error.Error;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.ParsedKey;
import mxrlin.config.parser.ParsedObject;
import mxrlin.config.reflection.FieldProperties;
import mxrlin.config.tree.ArrayNode;
import mxrlin.config.tree.ConfigNode;
import mxrlin.config.tree.ObjectNode;
import mxrlin.config.tree.ValueNode;

import java.util.List;

class YamlLineParser {
    private final List<String> lines;
    private final NameMaps nameMap;
    private final List<FieldProperties> fieldProperties;
    private final ChangeableResult<ObjectNode> result;
    private int index = 0;
    private int rootLine = -1;
    private int rootColumn = -1;

    YamlLineParser(
            List<String> lines,
            NameMaps nameMap,
            List<FieldProperties> fieldProperties,
            ChangeableResult<ObjectNode> result
    ) {
        this.lines = lines;
        this.nameMap = nameMap;
        this.fieldProperties = fieldProperties;
        this.result = result;
    }

    ConfigNode parseRoot() {
        skipEmptyAndComments();
        if (index >= lines.size()) {
            return null;
        }
        int baseIndent = countIndent(lines.get(index));
        rootLine = index + 1;
        rootColumn = baseIndent + 1;
        ConfigNode root = parseBlock(baseIndent, null, null);
        skipEmptyAndComments();
        if (index < lines.size()) {
            throw syntaxError("Unexpected content after parsed YAML block");
        }
        return root;
    }

    int getRootLine() {
        return rootLine;
    }

    int getRootColumn() {
        return rootColumn;
    }

    private ConfigNode parseBlock(int expectedIndent, ConfigNode parent, String segment) {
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
            return parseSequence(indent, parent, segment);
        }
        return parseMapping(indent, parent, segment);
    }

    private ObjectNode parseMapping(int mappingIndent, ConfigNode parent, String segment) {
        return parseMapping(mappingIndent, new ObjectNode(parent, segment));
    }

    private ObjectNode parseMapping(int mappingIndent, ObjectNode mapNode) {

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
                throw syntaxError("Unexpected indentation");
            }

            String content = stripCommentOutsideQuotes(line.substring(indent)).trim();
            if (isSequenceItem(content)) {
                break;
            }

            int colonIdx = findUnquotedColon(content);
            if (colonIdx <= 0) {
                throw syntaxError("Expected 'key: value': " + content);
            }

            String rawKeyText = content.substring(0, colonIdx).trim();
            validateQuotedScalar(rawKeyText, index + 1, indent + 1);
            String rawKey = unquote(rawKeyText);
            String rest = content.substring(colonIdx + 1).trim();
            int lineNumber = index + 1;
            index++;

            if (!rest.isEmpty()) {
                Object scalar = parseScalar(rest, lineNumber, indent + colonIdx + 2);
                ValueNode leaf = createValueNode(mapNode, rawKey, scalar);
                mapNode.put(rawKey, leaf);
            } else {
                skipEmptyAndComments();
                if (index < lines.size() && countIndent(lines.get(index)) > mappingIndent) {
                    int childIndent = countIndent(lines.get(index));
                    ConfigNode child = parseBlock(childIndent, mapNode, rawKey);
                    if (child != null) {
                        mapNode.put(rawKey, child);
                    } else {
                        mapNode.put(rawKey, new ValueNode(mapNode, rawKey, null));
                    }
                } else {
                    mapNode.put(rawKey, new ValueNode(mapNode, rawKey, null));
                }
            }
        }

        return mapNode;
    }

    private ArrayNode parseSequence(int seqIndent, ConfigNode parent, String segment) {
        ArrayNode arrayNode = new ArrayNode(parent, segment);
        int itemIndex = 0;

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
                throw syntaxError("Invalid sequence indentation");
            }

            String content = stripCommentOutsideQuotes(line.substring(indent)).trim();
            if (!isSequenceItem(content)) {
                break;
            }

            String afterDash = content.substring(1).trim();
            String itemSegment = String.valueOf(itemIndex++);
            int lineNumber = index + 1;
            index++;

            if (!afterDash.isEmpty()) {
                int colonIdx = findUnquotedColon(afterDash);
                if (colonIdx > 0) {
                    ObjectNode itemNode = new ObjectNode(arrayNode, itemSegment);
                    String rawKeyText = afterDash.substring(0, colonIdx).trim();
                    validateQuotedScalar(rawKeyText, lineNumber, seqIndent + 3);
                    String rawKey = unquote(rawKeyText);
                    String rest = afterDash.substring(colonIdx + 1).trim();
                    if (rest.isEmpty()) {
                        itemNode.put(rawKey, new ValueNode(itemNode, rawKey, null));
                    } else {
                        Object scalar = parseScalar(rest, lineNumber, seqIndent + colonIdx + 4);
                        itemNode.put(rawKey, createValueNode(itemNode, rawKey, scalar));
                    }
                    skipEmptyAndComments();
                    if (index < lines.size() && countIndent(lines.get(index)) > seqIndent) {
                        parseMapping(countIndent(lines.get(index)), itemNode);
                    }
                    arrayNode.add(itemNode);
                } else {
                    Object scalar = parseScalar(afterDash, lineNumber, seqIndent + 3);
                    ValueNode itemNode = createValueNode(arrayNode, itemSegment, scalar);
                    arrayNode.add(itemNode);
                }
            } else {
                skipEmptyAndComments();
                if (index < lines.size() && countIndent(lines.get(index)) > seqIndent) {
                    int childIndent = countIndent(lines.get(index));
                    ConfigNode child = parseBlock(childIndent, arrayNode, itemSegment);
                    if (child != null) {
                        arrayNode.add(child);
                    } else {
                        arrayNode.add(new ValueNode(arrayNode, itemSegment, null));
                    }
                } else {
                    arrayNode.add(new ValueNode(arrayNode, itemSegment, null));
                }
            }
        }

        return arrayNode;
    }

    private ValueNode createValueNode(ConfigNode parent, String segment, Object rawValue) {
        ValueNode leaf = new ValueNode(parent, segment, rawValue);

        if (fieldProperties != null && !fieldProperties.isEmpty()) {
            ParsedKey leafKey = leaf.toParsedKey(nameMap);
            FieldProperties matched = findKeyProperties(fieldProperties, leafKey);
            if (matched != null && matched.getType() != null) {
                Class<?> targetType = matched.getType();
                try {
                    Object converted = convertScalar(rawValue, targetType);
                    return new ValueNode(parent, segment, converted);
                } catch (ConvertionException e) {
                    result.addError(new Error(
                            103,
                            "Couldn't convert '" + rawValue + "' to " + targetType,
                            e
                    ));
                }
            }
        }

        return leaf;
    }

    private Object convertScalar(Object rawValue, Class<?> targetType) {
        if (targetType == null || targetType == Object.class) {
            return rawValue;
        }
        if (rawValue == null) {
            return ParsedObject.defaultValueFor(targetType);
        }
        if (targetType.isInstance(rawValue)) {
            return rawValue;
        }
        return ParsedObject.convert(String.valueOf(rawValue), targetType);
    }

    private FieldProperties findKeyProperties(List<FieldProperties> list, ParsedKey targetKey) {
        for (FieldProperties entry : list) {
            if (targetKey.equals(entry)) {
                return entry;
            }
        }
        return null;
    }

    private Object parseScalar(String raw, int line, int column) {
        validateQuotedScalar(raw, line, column);
        if (raw.startsWith("[") || raw.startsWith("{") || raw.startsWith("&")
                || raw.startsWith("*") || raw.startsWith("!") || raw.startsWith("|") || raw.startsWith(">")) {
            throw syntaxError("Unsupported YAML scalar form", line, column);
        }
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

    private void validateQuotedScalar(String raw, int line, int column) {
        if (raw.startsWith("\"") && (!raw.endsWith("\"") || raw.length() < 2)) {
            throw syntaxError("Unterminated double-quoted scalar", line, column);
        }
        if (raw.startsWith("'") && (!raw.endsWith("'") || raw.length() < 2)) {
            throw syntaxError("Unterminated single-quoted scalar", line, column);
        }
        if (raw.startsWith("\"") && raw.endsWith("\"")) {
            for (int i = 1; i < raw.length() - 1; i++) {
                if (raw.charAt(i) == '\\') {
                    if (i + 1 >= raw.length() - 1 || "\"\\nt".indexOf(raw.charAt(i + 1)) < 0) {
                        throw syntaxError("Unsupported escape in double-quoted scalar", line, column + i);
                    }
                    i++;
                }
            }
        }
        if (raw.startsWith("'") && raw.endsWith("'")) {
            for (int i = 1; i < raw.length() - 1; i++) {
                if (raw.charAt(i) == '\'' && (i + 1 >= raw.length() - 1 || raw.charAt(i + 1) != '\'')) {
                    throw syntaxError("Single quotes inside a quoted scalar must be doubled", line, column + i);
                }
                if (raw.charAt(i) == '\'') {
                    i++;
                }
            }
        }
    }

    private YamlSyntaxException syntaxError(String message) {
        int line = Math.min(index + 1, lines.size());
        int column = index < lines.size() ? countIndent(lines.get(index)) + 1 : 1;
        return syntaxError(message, line, column);
    }

    private YamlSyntaxException syntaxError(String message, int line, int column) {
        return new YamlSyntaxException(message, line, column);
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
