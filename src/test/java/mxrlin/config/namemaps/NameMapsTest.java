/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.namemaps;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class NameMapsTest {

    private static final String[] WORDS = {"hello", "world"};

    /**
     * Verifies the expected casing and separators produced by every supported name map.
     */
    @Test
    void formatsWordsAccordingToEveryNameMap() {
        Map<NameMaps, String> expectedNames = Map.of(
                NameMaps.CAMELCASE, "helloWorld",
                NameMaps.PASCALCASE, "HelloWorld",
                NameMaps.SNAKECASE, "hello_world",
                NameMaps.SCREAMINGSNAKECASE, "HELLO_WORLD",
                NameMaps.KEBABCASE, "hello-world",
                NameMaps.TRAINCASE, "Hello-World",
                NameMaps.DOTCASE, "hello.world"
        );

        for (NameMaps nameMap : NameMaps.values()) {
            assertEquals(expectedNames.get(nameMap), nameMap.getInstance().toName(WORDS),
                    nameMap.name() + " formatting");
        }
    }

    /**
     * Verifies that each name map can tokenize its own formatted name back into the original words.
     */
    @Test
    void tokenizesEachMapsFormattedNameBackIntoItsWords() {
        for (NameMaps nameMap : NameMaps.values()) {
            String formatted = nameMap.getInstance().toName(WORDS);

            assertArrayEquals(WORDS, nameMap.getInstance().toList(formatted),
                    nameMap.name() + " tokenization");
        }
    }

    /**
     * Verifies that tokenizer-based maps recognize delimiters, camel case, and acronyms.
     */
    @Test
    void tokenizerBasedMapsSplitDelimitersCamelCaseAndAcronyms() {
        String[] expected = {"http", "server2", "port", "value"};
        String name = "HTTPServer2Port_value";

        for (NameMaps nameMap : NameMaps.values()) {
            if (nameMap == NameMaps.TRAINCASE) {
                continue;
            }
            assertArrayEquals(expected, nameMap.getInstance().toList(name),
                    nameMap.name() + " tokenization");
        }
    }

    /**
     * Verifies that Train-Case tokenization splits on hyphens and normalizes token casing.
     */
    @Test
    void trainCaseSplitsOnHyphensAndNormalizesTokens() {
        assertArrayEquals(
                new String[]{"alpha", "beta"},
                NameMaps.TRAINCASE.getInstance().toList("Alpha-BETA")
        );
    }

    /**
     * Verifies that every name map formats null and empty word arrays as an empty string.
     */
    @Test
    void formatsNullAndEmptyWordListsAsEmptyStrings() {
        for (NameMaps nameMap : NameMaps.values()) {
            assertEquals("", nameMap.getInstance().toName(null), nameMap.name() + " null words");
            assertEquals("", nameMap.getInstance().toName(new String[0]), nameMap.name() + " empty words");
        }
    }
}
