/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.registry;

import java.util.HashMap;

public class EditableRegistry<K, T> extends Registry<K, T> {

    public EditableRegistry() {
        super(new HashMap<>());
    }

    public boolean register(K key, T value) {
        if (exists(key)) return false;
        registry.put(key, value);
        return true;
    }

    public Registry<K, T> immutable() {
        return new Registry<>(this.registry);
    }

}
