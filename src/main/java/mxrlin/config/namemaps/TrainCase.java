/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.namemaps;

public class TrainCase implements INameMap {

    @Override
    public String[] toList(String name) {
        String[] split = name.split(String.valueOf('-'));
        String[] newArr = new String[split.length];
        for (int i = 0; i < split.length; i++) {
            newArr[i] = split[i].toLowerCase();
        }
        return newArr;
    }

    @Override
    public String toName(String[] words) {
        if (words == null || words.length == 0) {
            return "";
        }

        int estimatedLength = words.length - 1;
        for (String word : words) {
            if (word != null) {
                estimatedLength += word.length();
            }
        }

        StringBuilder sb = new StringBuilder(estimatedLength);
        for (String word : words) {
            if (word == null || word.isEmpty()) {
                continue;
            }
            if (!sb.isEmpty()) {
                sb.append('-');
            }
            sb.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) {
                sb.append(word.substring(1).toLowerCase());
            }
        }

        return sb.toString();
    }

}
