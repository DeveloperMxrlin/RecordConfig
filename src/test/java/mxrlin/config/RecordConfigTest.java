/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config;

import java.util.concurrent.atomic.AtomicInteger;

import mxrlin.config.error.ErrorHandler;
import mxrlin.config.error.Result;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecordConfigTest {

    private final RecordConfigFactory factory = RecordConfigFactory.getDefaultFactory();

    /**
     * Verifies loading a record from properties, including nested values, arrays, and an enum.
     */
    @Test
    void loadsRecordFromPropertiesIncludingNestedValuesArraysAndEnum() {
        TestRecord record = factory.newLoader()
                .fromResource("/record-config/properties/valid-record.properties")
                .load(TestRecord.class);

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
     * Verifies loading a regular class and populating its fields from a properties resource.
     */
    @Test
    void loadsRegularClassFromProperties() {
        TestClass instance = factory.newLoader()
                .fromResource("/record-config/properties/valid-class.properties")
                .load(TestClass.class);

        assertNotNull(instance);
        assertEquals("WorkerService", instance.getName());
        assertEquals(42, instance.getRetries());
        assertTrue(instance.isEnabled());
        assertEquals("HIGH", instance.getLevel());
        assertEquals("deep.class.value", instance.getMultiplePathsDeep());
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, instance.getTags());
    }

    /**
     * Verifies that an omitted record value is populated from its declared default.
     */
    @Test
    void appliesDefaultForOmittedValue() {
        TestRecord record = factory.newLoader()
                .fromResource("/record-config/properties/defaulted-record.properties")
                .load(TestRecord.class);

        assertNotNull(record);
        assertEquals("Minimal App", record.text());
        assertEquals(5, record.number());
        assertFalse(record.active());
        assertEquals("PROD", record.environment());
        assertEquals("/tmp/deep/path", record.multiplePathsDeep());
        assertArrayEquals(new int[]{80, 443}, record.ports());
        assertEquals(TestRecord.SampleMode.SAFE, record.mode());
    }

    /**
     * Verifies that the default factory loads equivalent record data from JSON and YAML resources.
     */
    @Test
    void loadsJsonAndYamlUsingTheDefaultFactory() {
        TestRecord jsonRecord = factory.newLoader()
                .fromResource("/record-config/formats/record.json")
                .load(TestRecord.class);
        assertNotNull(jsonRecord);
        assertEquals("Json Service", jsonRecord.text());
        assertEquals(8, jsonRecord.number());
        assertTrue(jsonRecord.active());
        assertEquals("stage", jsonRecord.environment());
        assertEquals("json/deep/path", jsonRecord.multiplePathsDeep());
        assertArrayEquals(new int[]{3000, 3001}, jsonRecord.ports());
        assertEquals(TestRecord.SampleMode.STRICT, jsonRecord.mode());

        TestRecord yamlRecord = factory.newLoader()
                .fromResource("/record-config/formats/record.yaml")
                .load(TestRecord.class);
        assertNotNull(yamlRecord);
        assertEquals("Yaml Service", yamlRecord.text());
        assertEquals(6, yamlRecord.number());
        assertTrue(yamlRecord.active());
        assertEquals("PROD", yamlRecord.environment());
        assertEquals("yaml/deep/path", yamlRecord.multiplePathsDeep());
        assertArrayEquals(new int[]{5000, 5001}, yamlRecord.ports());
        assertEquals(TestRecord.SampleMode.FAST, yamlRecord.mode());
    }

    /**
     * Verifies that explicit source priorities win regardless of registration order and retain lower-priority values.
     */
    @Test
    void explicitPriorityWinsRegardlessOfSourceRegistrationOrder() {
        TestRecord overrideAddedLast = factory.newLoader()
                .fromResource("/record-config/properties/valid-record.properties", 1)
                .fromResource("/record-config/properties/high-priority-override.properties", 10)
                .load(TestRecord.class);
        assertNotNull(overrideAddedLast);
        assertHighPriorityValuesAndRetainedDefaults(overrideAddedLast);

        TestRecord overrideAddedFirst = factory.newLoader()
                .fromResource("/record-config/properties/high-priority-override.properties", 10)
                .fromResource("/record-config/properties/valid-record.properties", 1)
                .load(TestRecord.class);
        assertNotNull(overrideAddedFirst);
        assertHighPriorityValuesAndRetainedDefaults(overrideAddedFirst);
    }

    /**
     * Verifies that the later source overrides matching values when source priorities are assigned automatically.
     */
    @Test
    void laterSourceWinsWhenPrioritiesAreAssignedAutomatically() {
        TestRecord record = factory.newLoader()
                .fromResource("/record-config/properties/valid-record.properties")
                .fromResource("/record-config/properties/later-override.properties")
                .load(TestRecord.class);

        assertNotNull(record);
        assertEquals("Last-added source", record.text());
        assertEquals(7, record.number());
        assertEquals("/var/lib/app/data", record.multiplePathsDeep());
    }

    /**
     * Verifies that loading reports a required-value error and aborts object creation when the value is missing.
     */
    @Test
    void loadResultReportsMissingRequiredValue() {
        Result<TestRecord> result = loadWithAbortOnErrors(
                "/record-config/errors/missing-required.properties");

        assertError(result, 51);
    }

    /**
     * Verifies that loading reports a validation error when a value is outside its allowed range.
     */
    @Test
    void loadResultReportsOutOfRangeValue() {
        Result<TestRecord> result = loadWithAbortOnErrors(
                "/record-config/errors/out-of-range.properties");

        assertError(result, 53);
    }

    /**
     * Verifies that loading reports an error when a property cannot be converted to its target type.
     */
    @Test
    void loadResultReportsUnconvertibleValue() {
        Result<TestRecord> result = loadWithAbortOnErrors(
                "/record-config/errors/unconvertible-number.properties");

        assertError(result, 303);
    }

    /**
     * Verifies that blank text and an unsupported environment are both reported as validation errors.
     */
    @Test
    void loadResultReportsBlankAndUnsupportedValues() {
        Result<TestRecord> blankTextResult = loadWithAbortOnErrors(
                "/record-config/errors/blank-text.properties");
        assertError(blankTextResult, 54);

        Result<TestRecord> unsupportedEnvironmentResult = loadWithAbortOnErrors(
                "/record-config/errors/unsupported-environment.properties");
        assertError(unsupportedEnvironmentResult, 55);
    }

    /**
     * Verifies that loading reports a setup error when the requested resource does not exist.
     */
    @Test
    void loadResultReportsMissingResource() {
        Result<TestRecord> result = loadWithAbortOnErrors(
                "/record-config/errors/not-present.properties");

        assertError(result, 14);
    }

    @Test
    void loadResultExposesErrorsAndValueWhenHandlerContinues() {
        AtomicInteger handledErrors = new AtomicInteger();
        RecordConfigFactory continueFactory = RecordConfigFactory.builder()
                .useDefaults()
                .errorHandler(error -> {
                    handledErrors.incrementAndGet();
                    return false;
                })
                .build();

        Result<TestRecord> result = continueFactory.newLoader()
                .fromResource("/record-config/errors/out-of-range.properties")
                .loadResult(TestRecord.class);

        assertTrue(result.hadErrors());
        assertTrue(result.hasResult());
        assertTrue(result.getErrors().stream().anyMatch(error -> error.getCode() == 53));
        assertTrue(handledErrors.get() > 0);
    }

    @Test
    void loadThrowsWhenHandlerContinuesAfterErrors() {
        AtomicInteger handledErrors = new AtomicInteger();
        RecordConfigFactory continueFactory = RecordConfigFactory.builder()
                .useDefaults()
                .errorHandler(error -> {
                    handledErrors.incrementAndGet();
                    return false;
                })
                .build();

        ConfigLoaderException exception = assertThrows(ConfigLoaderException.class, () -> continueFactory.newLoader()
                .fromResource("/record-config/errors/out-of-range.properties")
                .load(TestRecord.class));

        assertTrue(exception.getErrors().stream().anyMatch(error -> error.getCode() == 53));
        assertTrue(handledErrors.get() > 0);
    }

    private Result<TestRecord> loadWithAbortOnErrors(String resource) {
        RecordConfigFactory quietFactory = RecordConfigFactory.builder()
                .useDefaults()
                .errorHandler(ErrorHandler.SILENT_ABORT)
                .build();
        return quietFactory.newLoader()
                .fromResource(resource)
                .loadResult(TestRecord.class);
    }

    private void assertError(Result<?> result, int expectedCode) {
        assertTrue(result.hadErrors(), "Expected error code " + expectedCode);
        assertTrue(result.getErrors().stream().anyMatch(error -> error.getCode() == expectedCode),
                () -> "Expected error code " + expectedCode + " but got " + result.getErrors());
        assertNull(result.getResult(), "SILENT_ABORT returns without a partially loaded object");
    }

    private void assertHighPriorityValuesAndRetainedDefaults(TestRecord record) {
        assertEquals("High Priority Text", record.text());
        assertEquals(9, record.number());
        assertEquals("/override/high/path", record.multiplePathsDeep());
        assertTrue(record.active());
        assertEquals("dev", record.environment());
        assertArrayEquals(new int[]{8080, 8443, 9090}, record.ports());
        assertEquals(TestRecord.SampleMode.FAST, record.mode());
    }
}