/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.parser;

import mxrlin.config.error.ConvertionException;

import java.util.Arrays;

public class ParsedObject {

    private ParsedKey key;
    private Object value;

    public ParsedObject(ParsedKey key, Object value) {
        this.key = key;
        this.value = value;
    }

    public ParsedObject(ParsedKey key, String value, Class<?> type) {
        this.key = key;
        this.value = convert(value, type);
    }

    public ParsedKey getKey() {
        return key;
    }

    public Object get() {
        return value;
    }

    public boolean isNumber() {
        return value != null && value instanceof Number;
    }

    public String getString() {
        return value == null ? null : String.valueOf(value);
    }

    public boolean getBoolean() {
        if (value instanceof Boolean b) return b;
        return Boolean.parseBoolean(getString().trim());
    }

    public byte getByte() {
        if (value instanceof Number n) return n.byteValue();
        return Byte.parseByte(getString().trim());
    }

    public short getShort() {
        if (value instanceof Number n) return n.shortValue();
        return Short.parseShort(getString().trim());
    }

    public int getInt() {
        if (value instanceof Number n) return n.intValue();
        return Integer.parseInt(getString().trim());
    }

    public long getLong() {
        if (value instanceof Number n) return n.longValue();
        return Long.parseLong(getString().trim());
    }

    public float getFloat() {
        if (value instanceof Number n) return n.floatValue();
        return Float.parseFloat(getString().trim());
    }

    public double getDouble() {
        if (value instanceof Number n) return n.doubleValue();
        return Double.parseDouble(getString().trim());
    }

    public char getChar() {
        if (value instanceof Character c) return c;
        String s = getString();
        if (s == null || s.isEmpty()) {
            throw new IllegalArgumentException("Value is null or empty, thus cannot convert to char");
        }
        return s.charAt(0);
    }

    public boolean[] getBooleanArray() {
        if (value instanceof boolean[] arr) return arr;
        String[] parts = splitArrayString(getString());
        boolean[] result = new boolean[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Boolean.parseBoolean(parts[i]);
        }
        return result;
    }

    public byte[] getByteArray() {
        if (value instanceof byte[] arr) return arr;
        String[] parts = splitArrayString(getString());
        byte[] result = new byte[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Byte.parseByte(parts[i]);
        }
        return result;
    }

    public short[] getShortArray() {
        if (value instanceof short[] arr) return arr;
        String[] parts = splitArrayString(getString());
        short[] result = new short[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Short.parseShort(parts[i]);
        }
        return result;
    }

    public int[] getIntArray() {
        if (value instanceof int[] arr) return arr;
        String[] parts = splitArrayString(getString());
        int[] result = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Integer.parseInt(parts[i]);
        }
        return result;
    }

    public long[] getLongArray() {
        if (value instanceof long[] arr) return arr;
        String[] parts = splitArrayString(getString());
        long[] result = new long[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Long.parseLong(parts[i]);
        }
        return result;
    }

    public float[] getFloatArray() {
        if (value instanceof float[] arr) return arr;
        String[] parts = splitArrayString(getString());
        float[] result = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Float.parseFloat(parts[i]);
        }
        return result;
    }

    public double[] getDoubleArray() {
        if (value instanceof double[] arr) return arr;
        String[] parts = splitArrayString(getString());
        double[] result = new double[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Double.parseDouble(parts[i]);
        }
        return result;
    }

    public char[] getCharArray() {
        if (value instanceof char[] arr) return arr;
        String[] parts = splitArrayString(getString());
        char[] result = new char[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = parts[i].isEmpty() ? '\0' : parts[i].charAt(0);
        }
        return result;
    }

    public String[] getStringArray() {
        if (value instanceof String[] arr) return arr;
        return splitArrayString(getString());
    }

    private String[] splitArrayString(String raw) {
        if (raw == null) return new String[0];
        String trimmed = raw.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]") && trimmed.length() >= 2) {
            trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
        }
        if (trimmed.isEmpty()) {
            return new String[0];
        }
        return Arrays.stream(trimmed.split(","))
                .map(String::trim)
                .toArray(String[]::new);
    }

    public Object as(Class<?> type) {
        if (type == null) throw new IllegalArgumentException("TargetType cannot be null");
        if (value == null) return null;
        if (type.isInstance(value)) return value;

        if (type == boolean.class) return getBoolean();
        if (type == byte.class) return getByte();
        if (type == short.class) return getShort();
        if (type == int.class) return getInt();
        if (type == long.class) return getLong();
        if (type == float.class) return getFloat();
        if (type == double.class) return getDouble();
        if (type == char.class) return getChar();

        if (type == int[].class) return getIntArray();
        if (type == long[].class) return getLongArray();
        if (type == double[].class) return getDoubleArray();
        if (type == float[].class) return getFloatArray();
        if (type == boolean[].class) return getBooleanArray();
        if (type == byte[].class) return getByteArray();
        if (type == short[].class) return getShortArray();
        if (type == char[].class) return getCharArray();
        if (type == String[].class) return getStringArray();

        return convert(getString(), type);
    }

    @SuppressWarnings("unchecked")
    public <T> T asTyped(Class<T> type) {
        return (T) as(type);
    }

    @Override
    public String toString() {
        return "ParsedObject{" +
                "key=" + key.toString() + ";" +
                "value=" + value +
                '}';
    }

    public static Object convert(String raw, Class<?> targetType) {
        try {

            if (raw == null || targetType == String.class || targetType == Object.class) {
                return raw;
            }
            if (targetType == boolean.class || targetType == Boolean.class) {
                return Boolean.parseBoolean(raw.trim());
            }
            if (targetType == byte.class || targetType == Byte.class) {
                return Byte.parseByte(raw.trim());
            }
            if (targetType == short.class || targetType == Short.class) {
                return Short.parseShort(raw.trim());
            }
            if (targetType == int.class || targetType == Integer.class) {
                return Integer.parseInt(raw.trim());
            }
            if (targetType == long.class || targetType == Long.class) {
                return Long.parseLong(raw.trim());
            }
            if (targetType == float.class || targetType == Float.class) {
                return Float.parseFloat(raw.trim());
            }
            if (targetType == double.class || targetType == Double.class) {
                return Double.parseDouble(raw.trim());
            }
            if (targetType == char.class || targetType == Character.class) {
                return raw.isEmpty() ? '\0' : raw.charAt(0);
            }
            if (targetType == int[].class) {
                return new ParsedObject((ParsedKey) null, raw).getIntArray();
            }
            if (targetType == long[].class) {
                return new ParsedObject((ParsedKey) null, raw).getLongArray();
            }
            if (targetType == double[].class) {
                return new ParsedObject((ParsedKey) null, raw).getDoubleArray();
            }
            if (targetType == float[].class) {
                return new ParsedObject((ParsedKey) null, raw).getFloatArray();
            }
            if (targetType == boolean[].class) {
                return new ParsedObject((ParsedKey) null, raw).getBooleanArray();
            }
            if (targetType == byte[].class) {
                return new ParsedObject((ParsedKey) null, raw).getByteArray();
            }
            if (targetType == short[].class) {
                return new ParsedObject((ParsedKey) null, raw).getShortArray();
            }
            if (targetType == char[].class) {
                return new ParsedObject((ParsedKey) null, raw).getCharArray();
            }
            if (targetType == String[].class) {
                return new ParsedObject((ParsedKey) null, raw).getStringArray();
            }
            if (targetType.isEnum()) {
                @SuppressWarnings({"unchecked", "rawtypes"})
                Enum<?> enumVal = Enum.valueOf((Class<Enum>) targetType, raw.trim());
                return enumVal;
            }
        } catch (Exception e) {
            throw new ConvertionException("ConvertionException: " + e.getMessage());
        }
        throw new ConvertionException("Unsupported TargetType: " + targetType.getName());
    }

    public static Object defaultValueFor(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == char.class) return '\0';
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0.0f;
        if (type == double.class) return 0.0d;
        return null;
    }

}
