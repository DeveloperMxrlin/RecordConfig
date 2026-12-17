/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.namemaps;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

abstract class DefaultTokenizer implements INameMap {
    @Override
    public String[] toList(String name) {
        if (name == null || name.isBlank()) {
            return new String[0];
        }

        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);

            if (c == '_' || c == '-' || c == '.' || Character.isWhitespace(c)) {
                if (!current.isEmpty()) {
                    tokens.add(current.toString().toLowerCase(Locale.ROOT));
                    current.setLength(0);
                }
                continue;
            }

            if (!current.isEmpty() && Character.isUpperCase(c)) {
                char prev = name.charAt(i - 1);
                boolean prevIsLowerOrDigit = Character.isLowerCase(prev) || Character.isDigit(prev);
                boolean endOfAcronym = Character.isUpperCase(prev)
                        && (i + 1 < name.length())
                        && Character.isLowerCase(name.charAt(i + 1));

                if (prevIsLowerOrDigit || endOfAcronym) {
                    tokens.add(current.toString().toLowerCase(Locale.ROOT));
                    current.setLength(0);
                }
            }

            current.append(c);
        }

        if (!current.isEmpty()) {
            tokens.add(current.toString().toLowerCase(Locale.ROOT));
        }

        return tokens.toArray(new String[0]);
    }

}
