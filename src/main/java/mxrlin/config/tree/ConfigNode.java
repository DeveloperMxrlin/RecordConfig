/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.tree;

import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.ParsedKey;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class ConfigNode {

    private ConfigNode parent;
    private final String segment;

    protected ConfigNode(ConfigNode parent, String segment) {
        this.parent = parent;
        this.segment = segment;
    }

    public ConfigNode getParent() {
        return parent;
    }

    public void setParent(ConfigNode parent) {
        this.parent = parent;
    }

    public String getSegment() {
        return segment;
    }

    public boolean isRoot() {
        return parent == null;
    }

    public boolean isObject() {
        return this instanceof ObjectNode;
    }

    public boolean isArray() {
        return this instanceof ArrayNode;
    }

    public boolean isValue() {
        return this instanceof ValueNode;
    }

    public ObjectNode asObject() {
        if (this instanceof ObjectNode obj) return obj;
        throw new IllegalStateException("Node is not an ObjectNode: " + getClass().getSimpleName());
    }

    public ArrayNode asArray() {
        if (this instanceof ArrayNode arr) return arr;
        throw new IllegalStateException("Node is not an ArrayNode: " + getClass().getSimpleName());
    }

    public ValueNode asValue() {
        if (this instanceof ValueNode val) return val;
        throw new IllegalStateException("Node is not a ValueNode: " + getClass().getSimpleName());
    }

    public ParsedKey toParsedKey(NameMaps nameMap) {
        List<ConfigNode> chain = new ArrayList<>();
        ConfigNode current = this;
        while (current != null) {
            if (current.segment != null) {
                chain.add(current);
            }
            current = current.parent;
        }
        Collections.reverse(chain);

        List<String> parts = new ArrayList<>();
        for (ConfigNode node : chain) {
            String seg = node.segment;
            if (nameMap != null && !(node.parent instanceof ArrayNode)) {
                String[] mapped = nameMap.getInstance().toList(seg);
                if (mapped != null && mapped.length > 0) {
                    Collections.addAll(parts, mapped);
                    continue;
                }
            }
            parts.add(seg);
        }
        return new ParsedKey(parts.toArray(new String[0]));
    }

    public ParsedKey toParsedKey() {
        return toParsedKey(null);
    }

    public ConfigNode find(ParsedKey key) {
        return find(key, null);
    }

    public ConfigNode find(ParsedKey key, NameMaps nameMap) {
        if (key == null) return null;
        String[] parts = key.getKey();
        if (parts == null || parts.length == 0) return this;

        ConfigNode current = this;
        for (String part : parts) {
            if (current == null || part == null) return null;
            current = current.findChild(part, nameMap);
        }
        return current;
    }

    protected ConfigNode findChild(String part, NameMaps nameMap) {
        return null;
    }

    @Override
    public String toString() {
        return toParsedKey().toString();
    }
}
