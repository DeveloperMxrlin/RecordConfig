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

import java.io.IOException;
import java.io.Reader;
import java.util.List;

class JsonStreamReader {
    private final Reader reader;
    private final NameMaps nameMap;
    private final List<FieldProperties> fieldProperties;
    private final ChangeableResult<ObjectNode> result;

    private int currentChar;
    private int line = 1;
    private int column = 0;

    JsonStreamReader(
            Reader reader,
            NameMaps nameMap,
            List<FieldProperties> keyProperties,
            ChangeableResult<ObjectNode> result
    ) throws IOException {
        this.reader = reader;
        this.nameMap = nameMap;
        this.fieldProperties = keyProperties;
        this.result = result;
        advance();
    }

    ObjectNode parseRootObject() throws IOException {
        skipWhitespace();
        if (currentChar != '{') {
            throw syntaxError("Root JSON element must be an object");
        }
        ObjectNode root = parseObject(null, null);
        skipWhitespace();
        if (currentChar != -1) {
            throw syntaxError("Unexpected trailing character '" + (char) currentChar + "'");
        }
        return root;
    }

    private ConfigNode parseValue(ConfigNode parent, String segment) throws IOException {
        skipWhitespace();
        if (currentChar == -1) {
            throw syntaxError("Unexpected end of JSON input");
        }

        return switch (currentChar) {
            case '{' -> parseObject(parent, segment);
            case '[' -> parseArray(parent, segment);
            case '"' -> createValueNode(parent, segment, parseString());
            case 't' -> {
                parseLiteral("true");
                yield createValueNode(parent, segment, Boolean.TRUE);
            }
            case 'f' -> {
                parseLiteral("false");
                yield createValueNode(parent, segment, Boolean.FALSE);
            }
            case 'n' -> {
                parseLiteral("null");
                yield createValueNode(parent, segment, null);
            }
            default -> {
                if (currentChar == '-' || isDigit(currentChar)) {
                    yield createValueNode(parent, segment, parseNumber());
                }
                throw syntaxError("Unexpected character '" + (char) currentChar + "'");
            }
        };
    }

    private ObjectNode parseObject(ConfigNode parent, String segment) throws IOException {
        expect('{');
        ObjectNode objectNode = new ObjectNode(parent, segment);
        skipWhitespace();

        if (currentChar == '}') {
            advance();
            return objectNode;
        }

        while (true) {
            skipWhitespace();
            if (currentChar != '"') {
                throw syntaxError("Expected string key in object");
            }
            String key = parseString();
            skipWhitespace();
            expect(':');
            ConfigNode child = parseValue(objectNode, key);
            objectNode.put(key, child);

            skipWhitespace();
            if (currentChar == ',') {
                advance();
            } else if (currentChar == '}') {
                advance();
                break;
            } else {
                throw syntaxError("Expected ',' or '}' in object");
            }
        }
        return objectNode;
    }

    private ArrayNode parseArray(ConfigNode parent, String segment) throws IOException {
        expect('[');
        ArrayNode arrayNode = new ArrayNode(parent, segment);
        skipWhitespace();

        if (currentChar == ']') {
            advance();
            return arrayNode;
        }

        int index = 0;
        while (true) {
            String itemSegment = String.valueOf(index++);
            ConfigNode itemNode = parseValue(arrayNode, itemSegment);
            arrayNode.add(itemNode);

            skipWhitespace();
            if (currentChar == ',') {
                advance();
            } else if (currentChar == ']') {
                advance();
                break;
            } else {
                throw syntaxError("Expected ',' or ']' in array");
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

    private String parseString() throws IOException {
        expect('"');
        StringBuilder sb = new StringBuilder();

        while (currentChar != -1) {
            char c = (char) currentChar;
            if (c == '"') {
                advance();
                return sb.toString();
            }
            if (c == '\\') {
                advance();
                if (currentChar == -1) {
                    throw syntaxError("Unterminated escape sequence in string");
                }
                char escaped = (char) currentChar;
                switch (escaped) {
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case '/' -> sb.append('/');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> sb.append(parseUnicodeEscape());
                    default -> throw syntaxError("Invalid escape character '\\" + escaped + "'");
                }
                advance();
            } else {
                if (c < 0x20) {
                    throw syntaxError("Unescaped control character in string");
                }
                sb.append(c);
                advance();
            }
        }
        throw syntaxError("Unterminated string literal");
    }

    private char parseUnicodeEscape() throws IOException {
        StringBuilder hex = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            advance();
            if (currentChar == -1) {
                throw syntaxError("Incomplete unicode escape");
            }
            hex.append((char) currentChar);
        }
        try {
            return (char) Integer.parseInt(hex.toString(), 16);
        } catch (NumberFormatException e) {
            throw syntaxError("Invalid unicode escape '\\u" + hex + "'");
        }
    }

    private Number parseNumber() throws IOException {
        StringBuilder sb = new StringBuilder();
        boolean isFloating = false;

        if (currentChar == '-') {
            sb.append('-');
            advance();
        }

        if (currentChar == '0') {
            sb.append('0');
            advance();
        } else if (isDigit(currentChar)) {
            while (isDigit(currentChar)) {
                sb.append((char) currentChar);
                advance();
            }
        } else {
            throw syntaxError("Invalid number format");
        }

        if (currentChar == '.') {
            isFloating = true;
            sb.append('.');
            advance();
            if (!isDigit(currentChar)) {
                throw syntaxError("Expected digit after decimal point");
            }
            while (isDigit(currentChar)) {
                sb.append((char) currentChar);
                advance();
            }
        }

        if (currentChar == 'e' || currentChar == 'E') {
            isFloating = true;
            sb.append((char) currentChar);
            advance();
            if (currentChar == '+' || currentChar == '-') {
                sb.append((char) currentChar);
                advance();
            }
            if (!isDigit(currentChar)) {
                throw syntaxError("Expected digit in exponent");
            }
            while (isDigit(currentChar)) {
                sb.append((char) currentChar);
                advance();
            }
        }

        String numStr = sb.toString();
        try {
            if (isFloating) {
                return Double.parseDouble(numStr);
            }
            long longVal = Long.parseLong(numStr);
            if (longVal >= Integer.MIN_VALUE && longVal <= Integer.MAX_VALUE) {
                return (int) longVal;
            }
            return longVal;
        } catch (NumberFormatException e) {
            throw syntaxError("Number out of range: " + numStr);
        }
    }

    private void parseLiteral(String literal) throws IOException {
        for (int i = 0; i < literal.length(); i++) {
            if (currentChar != literal.charAt(i)) {
                throw syntaxError("Expected '" + literal + "'");
            }
            advance();
        }
    }

    private void skipWhitespace() throws IOException {
        while (currentChar != -1 && Character.isWhitespace(currentChar)) {
            advance();
        }
    }

    private void expect(char expected) throws IOException {
        if (currentChar != expected) {
            throw syntaxError("Expected '" + expected + "' but found '" + (char) currentChar + "'");
        }
        advance();
    }

    private boolean isDigit(int character) {
        return character >= '0' && character <= '9';
    }

    private void advance() throws IOException {
        currentChar = reader.read();
        if (currentChar == '\n') {
            line++;
            column = 0;
        } else if (currentChar != -1) {
            column++;
        }
    }

    private JsonSyntaxException syntaxError(String message) {
        return new JsonSyntaxException(message, line, column);
    }
}