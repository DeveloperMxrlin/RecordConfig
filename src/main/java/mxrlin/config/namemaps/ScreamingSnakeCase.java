/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.namemaps;

public class ScreamingSnakeCase extends SnakeCase {
    @Override
    public String toName(String[] list) {
        String s = super.toName(list);
        return s.toUpperCase();
    }
}
