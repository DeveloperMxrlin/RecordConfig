/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.namemaps;

abstract class GenericCase extends DefaultTokenizer {

    private final char betweenWords;

    public GenericCase(char betweenWords) {
        this.betweenWords = betweenWords;
    }

    @Override
    public String toName(String[] list) {
        if (list == null || list.length == 0) {
            return "";
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (String s : list) {
            if (!stringBuilder.isEmpty()) stringBuilder.append(betweenWords);
            stringBuilder.append(s.toLowerCase());
        }
        return stringBuilder.toString();
    }
}
