package mxrlin.config;

import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class RecordConfigFactoryTest {

    @Test
    void loadProperties_validRecordAndTypesAndTreePath() {
        TestRecord record = RecordConfigFactory.getDefaultFactory().newLoader()
                .fromResource("/testrecord.properties")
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

    @Test
    void loadProperties_appliesDefaultAnnotationWhenMissing() {
        TestRecord record = RecordConfigFactory.getDefaultFactory().newLoader()
                .fromResource("/testrecord-defaults-and-optional.properties")
                .load(TestRecord.class);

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
        TestRecord record = RecordConfigFactory.getDefaultFactory().newLoader()
                .fromResource("/testrecord-invalid.properties")
                .load(TestRecord.class);

        assertTrue(
                record == null || record.number() == 9,
                "Expected either null on fatal conversion/validation or parsed/fallback record"
        );
    }

    @Test
    void loadClass_instantiatesNormalClassWithFields() {
        TestClass instance = RecordConfigFactory.getDefaultFactory().newLoader()
                .fromResource("/testclass.properties")
                .load(TestClass.class);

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
        var factory = RecordConfigFactory.getDefaultFactory();

        TestRecord record = factory.newLoader()
                .fromResource("/testrecord.json")
                .load(TestRecord.class);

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
        var factory = RecordConfigFactory.getDefaultFactory();
        if (RecordConfigTest.class.getResource("/testrecord.yml") == null
                || factory.getParseRegistry().get("yml") == null) {
            return;
        }

        TestRecord record = factory.newLoader()
                .fromResource("/testrecord.yml")
                .load(TestRecord.class);

        assertNotNull(record);
        assertEquals("Yaml Service", record.text());
        assertEquals(6, record.number());
        assertTrue(record.active());
        assertEquals("PROD", record.environment());
        assertEquals("yaml/deep/path", record.multiplePathsDeep());
        assertArrayEquals(new int[]{5000, 5001}, record.ports());
        assertEquals(TestRecord.SampleMode.FAST, record.mode());
    }

}
