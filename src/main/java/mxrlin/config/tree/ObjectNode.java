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

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ObjectNode extends ConfigNode {

    private final Map<String, ConfigNode> children = new LinkedHashMap<>();

    public ObjectNode() {
        super(null, null);
    }

    public ObjectNode(ConfigNode parent, String segment) {
        super(parent, segment);
    }

    public void put(String key, ConfigNode child) {
        if (child != null) {
            child.setParent(this);
        }
        children.put(key, child);
    }

    public ConfigNode get(String key) {
        return children.get(key);
    }

    public boolean has(String key) {
        return children.containsKey(key);
    }

    public int size() {
        return children.size();
    }

    public Map<String, ConfigNode> getChildren() {
        return Collections.unmodifiableMap(children);
    }

    @Override
    protected ConfigNode findChild(String part, NameMaps nameMap) {
        ConfigNode direct = get(part);
        if (direct != null) {
            return direct;
        }
        if (nameMap != null) {
            for (Map.Entry<String, ConfigNode> entry : getChildren().entrySet()) {
                String[] mapped = nameMap.getInstance().toList(entry.getKey());
                if (mapped != null && mapped.length == 1 && part.equals(mapped[0])) {
                    return entry.getValue();
                }
            }
        }
        return null;
    }

}