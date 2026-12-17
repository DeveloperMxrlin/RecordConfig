/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.namemaps;

import java.util.Locale;

public class CamelCase extends DefaultTokenizer {

    @Override
    public String toName(String[] words) {
        if (words == null || words.length == 0) {
            return "";
        }

        int totalLen = 0;
        for (String w : words) {
            if (w != null) totalLen += w.length();
        }

        StringBuilder sb = new StringBuilder(totalLen);
        boolean isFirstWord = true;

        for (String word : words) {
            if (word == null || word.isEmpty()) {
                continue;
            }
            if (isFirstWord) {
                sb.append(word.toLowerCase(Locale.ROOT));
                isFirstWord = false;
            } else {
                sb.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) {
                    sb.append(word.substring(1).toLowerCase(Locale.ROOT));
                }
            }
        }
        return sb.toString();
    }
}