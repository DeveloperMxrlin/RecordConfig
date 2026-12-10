package mxrlin.config;

import org.junit.jupiter.api.Test;

import java.net.URL;

import static org.junit.jupiter.api.Assertions.*;

class RecordConfigTest {

    /*

    private URL requireResource(String path) {
        URL url = RecordConfigTest.class.getResource(path);
        assertNotNull(url, "Test resource not found: " + path);
        return url;
    }

    @Test
    void loadProperties_validRecordAndTypesAndTreePath() {
        RecordConfig recordConfig = new RecordConfig();
        TestRecord record = recordConfig.parse(
                TestRecord.class,
                requireResource("/testrecord.properties")
        );

        assertNotNull(record);
        assertEquals("Hello Config", record.text());
        assertEquals(7, record.number());
        assertTrue(record.active());
        assertEquals("dev", record.environment());
        assertEquals("/var/lib/app/data", record.multiplePathsDeep());
        assertArrayEquals(new int[]{8080, 8443, 9090}, record.ports());
        assertEquals(TestRecord.SampleMode.FAST, record.mode());
    }

    @Test
    void loadProperties_appliesDefaultAnnotationWhenMissing() {
        RecordConfig recordConfig = new RecordConfig();
        TestRecord record = recordConfig.parse(
                TestRecord.class,
                requireResource("/testrecord-defaults-and-optional.properties")
        );

        assertNotNull(record);
        assertEquals("Minimal App", record.text());
        assertEquals(5, record.number(), "@Default(\"5\") should apply when number is omitted");
        assertFalse(record.active());
        assertEquals("PROD", record.environment());
        assertEquals("/tmp/deep/path", record.multiplePathsDeep());
        assertArrayEquals(new int[]{80, 443}, record.ports());
        assertEquals(TestRecord.SampleMode.SAFE, record.mode());
    }

    @Test
    void loadProperties_handlesValidationAndConversionErrors() {
        RecordConfig recordConfig = new RecordConfig();
        TestRecord record = recordConfig.parse(
                TestRecord.class,
                requireResource("/testrecord-invalid.properties")
        );

        assertTrue(
                record == null || record.number() == 99,
                "Expected either null on fatal conversion/validation or parsed/fallback record"
        );
    }

    @Test
    void loadClass_instantiatesNormalClassWithFields() {
        RecordConfig recordConfig = new RecordConfig();
        TestClass instance = recordConfig.parse(
                TestClass.class,
                requireResource("/testclass.properties")
        );

        assertNotNull(instance);
        assertEquals("WorkerService", instance.getName());
        assertEquals(42, instance.getRetries());
        assertTrue(instance.isEnabled());
        assertEquals("HIGH", instance.getLevel());
        assertEquals("deep.class.value", instance.getMultiplePathsDeep());
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, instance.getTags());
    }

    @Test
    void loadJson_ifRegisteredInParseRegistry() {
        RecordConfig recordConfig = new RecordConfig();
        URL jsonUrl = RecordConfigTest.class.getResource("/testrecord.json");
        if (jsonUrl == null || recordConfig.getParseRegistry().getParser("json") == null) {
            return;
        }

        TestRecord record = recordConfig.parse(TestRecord.class, jsonUrl);
        assertNotNull(record);
        assertEquals("Json Service", record.text());
        assertEquals(8, record.number());
        assertTrue(record.active());
        assertEquals("stage", record.environment());
        assertEquals("json/deep/path", record.multiplePathsDeep());
        assertArrayEquals(new int[]{3000, 3001}, record.ports());
        assertEquals(TestRecord.SampleMode.STRICT, record.mode());
    }

    @Test
    void loadYaml_ifRegisteredInParseRegistry() {
        RecordConfig recordConfig = new RecordConfig();
        URL yamlUrl = RecordConfigTest.class.getResource("/testrecord.yml");
        if (yamlUrl == null || recordConfig.getParseRegistry().getParser("yml") == null) {
            return;
        }

        TestRecord record = recordConfig.parse(TestRecord.class, yamlUrl);
        assertNotNull(record);
        assertEquals("Yaml Service", record.text());
        assertEquals(6, record.number());
        assertTrue(record.active());
        assertEquals("PROD", record.environment());
        assertEquals("yaml/deep/path", record.multiplePathsDeep());
        assertArrayEquals(new int[]{5000, 5001}, record.ports());
        assertEquals(TestRecord.SampleMode.FAST, record.mode());
    }

     */
}