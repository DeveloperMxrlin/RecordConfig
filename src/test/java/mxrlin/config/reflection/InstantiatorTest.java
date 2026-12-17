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
import mxrlin.config.error.Result;
import mxrlin.config.parser.AbstractParser;
import mxrlin.config.tree.ObjectNode;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InstantiatorTest {

    private final RecordConfigFactory factory = RecordConfigFactory.getDefaultFactory();

    /**
     * Verifies instantiation of a record from the properties data used by the configuration loader.
     */
    @Test
    void instantiatesRecordFromPropertiesUsedByLoader() {
        List<FieldProperties> fieldSpecs = factory.getExtractor().extractFieldSpecs(TestRecord.class);
        ObjectNode root = parseProperties("/testrecord.properties", fieldSpecs);

        Result<TestRecord> result = factory.getInstantiator().instantiate(TestRecord.class, fieldSpecs, root);

        assertFalse(result.hadErrors(), result.getErrors().toString());
        TestRecord record = result.getResult();
        assertNotNull(record);
        assertEquals("Hello Config", record.text());
        assertEquals(7, record.number());
        assertTrue(record.active());
        assertEquals("dev", record.environment());
        assertEquals("/var/lib/app/data", record.multiplePathsDeep());
        assertArrayEquals(new int[]{8080, 8443, 9090}, record.ports());
        assertEquals(TestRecord.SampleMode.FAST, record.mode());
    }

    /**
     * Verifies instantiation of a regular class from the properties data used by the configuration loader.
     */
    @Test
    void instantiatesClassFromPropertiesUsedByLoader() {
        List<FieldProperties> fieldSpecs = factory.getExtractor().extractFieldSpecs(TestClass.class);
        ObjectNode root = parseProperties("/testclass.properties", fieldSpecs);

        Result<TestClass> result = factory.getInstantiator().instantiate(TestClass.class, fieldSpecs, root);

        assertFalse(result.hadErrors(), result.getErrors().toString());
        TestClass instance = result.getResult();
        assertNotNull(instance);
        assertEquals("WorkerService", instance.getName());
        assertEquals(42, instance.getRetries());
        assertTrue(instance.isEnabled());
        assertEquals("HIGH", instance.getLevel());
        assertEquals("deep.class.value", instance.getMultiplePathsDeep());
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, instance.getTags());
    }

    private ObjectNode parseProperties(String resource, List<FieldProperties> fieldSpecs) {
        InputStream stream = InstantiatorTest.class.getResourceAsStream(resource);
        assertNotNull(stream, "Missing properties test resource: " + resource);

        AbstractParser parser = factory.getParseRegistry().get("properties");
        Result<ObjectNode> result = parser.parse(stream, fieldSpecs);
        assertFalse(result.hadErrors(), result.getErrors().toString());
        return result.getResult();
    }
}