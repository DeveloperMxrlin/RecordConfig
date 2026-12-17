/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.registry;

import java.util.Map;

public class Registry<K, T> {

    protected final Map<K, T> registry;

    public Registry(Map<K, T> defaults) {
        this.registry = defaults;
    }

    public boolean exists(K key) {
        return registry.containsKey(key);
    }

    public T get(K key) {
        return registry.get(key);
    }

    public Map<K, T> getRegistry() {
        return Map.copyOf(registry);
    }
}
