/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.reflection;

import mxrlin.config.RecordConfigFactory;
import mxrlin.config.TestClass;
import mxrlin.config.TestRecord;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExtractorTest {

    private final RecordConfigFactory factory = RecordConfigFactory.getDefaultFactory();

    /**
     * Verifies extraction of mapped field names and Java types from a regular class used by the loader.
     */
    @Test
    void extractsConfigurationFieldsFromClassUsedByLoader() {
        Map<String, FieldProperties> fields = byMappedName(
                factory.getExtractor().extractFieldSpecs(TestClass.class)
        );

        assertEquals(Set.of("name", "retries", "enabled", "level", "multiplePathsDeep", "tags"), fields.keySet());
        assertEquals(String.class, fields.get("name").getType());
        assertEquals(int.class, fields.get("retries").getType());
        assertEquals(boolean.class, fields.get("enabled").getType());
        assertEquals(String[].class, fields.get("tags").getType());
    }

    /**
     * Verifies extraction of mapped component names and Java types from a record used by the loader.
     */
    @Test
    void extractsRecordComponentsUsedByLoader() {
        Map<String, FieldProperties> fields = byMappedName(
                factory.getExtractor().extractFieldSpecs(TestRecord.class)
        );

        assertEquals(Set.of("text", "number", "active", "environment", "multiplePathsDeep", "ports", "mode"),
                fields.keySet());
        assertEquals(String.class, fields.get("text").getType());
        assertEquals(int.class, fields.get("number").getType());
        assertEquals(boolean.class, fields.get("active").getType());
        assertEquals(int[].class, fields.get("ports").getType());
        assertEquals(TestRecord.SampleMode.class, fields.get("mode").getType());
    }

    private Map<String, FieldProperties> byMappedName(List<FieldProperties> fields) {
        return fields.stream().collect(Collectors.toMap(
                field -> field.transform(factory.getDefaultFieldNameMap()),
                Function.identity()
        ));
    }
}