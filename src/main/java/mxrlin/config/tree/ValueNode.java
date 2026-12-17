/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.tree;

import mxrlin.config.parser.ParsedKey;
import mxrlin.config.parser.ParsedObject;

public class ValueNode extends ConfigNode {

    private final ParsedObject parsedObject;

    public ValueNode(ConfigNode parent, String segment, Object rawValue) {
        super(parent, segment);
        this.parsedObject = new ParsedObject(toParsedKey(), rawValue);
    }

    public ValueNode(ConfigNode parent, String segment, ParsedObject parsedObject) {
        super(parent, segment);
        this.parsedObject = parsedObject;
    }

    public ParsedObject getParsedObject() {
        return parsedObject;
    }

    public Object get() {
        return parsedObject.get();
    }

    public boolean isNumber() {
        return parsedObject.isNumber();
    }

    public String getString() {
        return parsedObject.getString();
    }

    public boolean getBoolean() {
        return parsedObject.getBoolean();
    }

    public byte getByte() {
        return parsedObject.getByte();
    }

    public short getShort() {
        return parsedObject.getShort();
    }

    public int getInt() {
        return parsedObject.getInt();
    }

    public long getLong() {
        return parsedObject.getLong();
    }

    public float getFloat() {
        return parsedObject.getFloat();
    }

    public double getDouble() {
        return parsedObject.getDouble();
    }

    public char getChar() {
        return parsedObject.getChar();
    }

    public boolean[] getBooleanArray() {
        return parsedObject.getBooleanArray();
    }

    public byte[] getByteArray() {
        return parsedObject.getByteArray();
    }

    public short[] getShortArray() {
        return parsedObject.getShortArray();
    }

    public int[] getIntArray() {
        return parsedObject.getIntArray();
    }

    public long[] getLongArray() {
        return parsedObject.getLongArray();
    }

    public float[] getFloatArray() {
        return parsedObject.getFloatArray();
    }

    public double[] getDoubleArray() {
        return parsedObject.getDoubleArray();
    }

    public char[] getCharArray() {
        return parsedObject.getCharArray();
    }

    public String[] getStringArray() {
        return parsedObject.getStringArray();
    }

    public Object as(Class<?> type) {
        return parsedObject.as(type);
    }

    public <T> T asTyped(Class<T> type) {
        return parsedObject.asTyped(type);
    }

    @Override
    public ParsedKey toParsedKey() {
        return super.toParsedKey();
    }
}