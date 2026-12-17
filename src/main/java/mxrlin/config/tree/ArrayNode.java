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
import mxrlin.config.parser.ParsedObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ArrayNode extends ConfigNode {

    private final List<ConfigNode> items = new ArrayList<>();

    public ArrayNode(ConfigNode parent, String segment) {
        super(parent, segment);
    }

    public void add(ConfigNode item) {
        if (item != null) {
            item.setParent(this);
        }
        items.add(item);
    }

    public ConfigNode get(int index) {
        return items.get(index);
    }

    public ConfigNode set(int index, ConfigNode item) {
        return items.set(index, item);
    }

    public int size() {
        return items.size();
    }

    public List<ConfigNode> getItems() {
        return Collections.unmodifiableList(items);
    }

    @Override
    protected ConfigNode findChild(String part, NameMaps nameMap) {
        try {
            int idx = Integer.parseInt(part);
            if (idx >= 0 && idx < size()) {
                return get(idx);
            }
        } catch (NumberFormatException ignored) {
        }
        return null;
    }

    public Object toObject(Class<?> targetType) {
        if (items == null || items.isEmpty()) return ParsedObject.defaultValueFor(targetType);

        String[] strings = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i) instanceof ValueNode vn) {
                strings[i] = vn.getParsedObject().getString();
            }
        }

        return ParsedObject.convert(Arrays.toString(strings), targetType);
    }
}