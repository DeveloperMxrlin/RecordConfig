package mxrlin.config.parser.impl.json;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonStreamReader {
    private final Reader reader;
    private int currentChar;
    private int line = 1;
    private int column = 0;

    JsonStreamReader(Reader reader) throws IOException {
        this.reader = reader;
        advance();
    }

    Object parseDocument() throws IOException {
        skipWhitespace();
        Object value = parseValue();
        skipWhitespace();
        if (currentChar != -1) {
            throw syntaxError("Unexpected trailing character '" + (char) currentChar + "'");
        }
        return value;
    }

    private Object parseValue() throws IOException {
        skipWhitespace();
        if (currentChar == -1) {
            throw syntaxError("Unexpected end of JSON input");
        }

        return switch (currentChar) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> parseString();
            case 't' -> parseLiteral("true", Boolean.TRUE);
            case 'f' -> parseLiteral("false", Boolean.FALSE);
            case 'n' -> parseLiteral("null", null);
            default -> {
                if (currentChar == '-' || Character.isDigit(currentChar)) {
                    yield parseNumber();
                }
                throw syntaxError("Unexpected character '" + (char) currentChar + "'");
            }
        };
    }

    private Map<String, Object> parseObject() throws IOException {
        expect('{');
        Map<String, Object> map = new LinkedHashMap<>();
        skipWhitespace();

        if (currentChar == '}') {
            advance();
            return map;
        }

        while (true) {
            skipWhitespace();
            if (currentChar != '"') {
                throw syntaxError("Expected string key in object");
            }
            String key = parseString();
            skipWhitespace();
            expect(':');
            Object value = parseValue();
            map.put(key, value);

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
        return map;
    }

    private List<Object> parseArray() throws IOException {
        expect('[');
        List<Object> list = new ArrayList<>();
        skipWhitespace();

        if (currentChar == ']') {
            advance();
            return list;
        }

        while (true) {
            list.add(parseValue());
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
        return list;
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
        } else if (Character.isDigit(currentChar)) {
            while (Character.isDigit(currentChar)) {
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
            if (!Character.isDigit(currentChar)) {
                throw syntaxError("Expected digit after decimal point");
            }
            while (Character.isDigit(currentChar)) {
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
            if (!Character.isDigit(currentChar)) {
                throw syntaxError("Expected digit in exponent");
            }
            while (Character.isDigit(currentChar)) {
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

    private Object parseLiteral(String literal, Object value) throws IOException {
        for (int i = 0; i < literal.length(); i++) {
            if (currentChar != literal.charAt(i)) {
                throw syntaxError("Expected '" + literal + "'");
            }
            advance();
        }
        return value;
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
        return new JsonSyntaxException(message + " at line " + line + ", column " + column);
    }
}
