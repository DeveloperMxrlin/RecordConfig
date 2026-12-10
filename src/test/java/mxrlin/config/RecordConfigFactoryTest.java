package mxrlin.config;

import mxrlin.config.error.Result;
import org.junit.jupiter.api.Test;

import java.net.URL;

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
        URL yamlUrl = RecordConfigFactoryTest.class.getResource("/testrecord.yml");
        if (yamlUrl == null || factory.getParseRegistry().get("yml") == null) {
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

    @Test
    void multipleSources_higherPriorityWinsAndLaterAddedHasHigherDefaultPriority() {
        // Basis hat explizit niedrige Priorität (1), Override-Source hat höhere Priorität (10)
        TestRecord record = RecordConfigFactory.getDefaultFactory().newLoader()
                .fromResource("/testrecord.properties", 1)
                .fromResource("/testrecord-override-high.properties", 10)
                .load(TestRecord.class);

        assertNotNull(record);
        assertEquals("High Priority Text", record.text(), "Higher priority source should override text");
        assertEquals(9, record.number(), "Higher priority source should override number");
        assertEquals("/override/high/path", record.multiplePathsDeep(), "Higher priority source should override nested path");
        // Nicht in der High-Priority-Datei enthaltene Felder bleiben aus der niedrigeren Source erhalten
        assertTrue(record.active());
        assertEquals("dev", record.environment());
        assertArrayEquals(new int[]{8080, 8443, 9090}, record.ports());
        assertEquals(TestRecord.SampleMode.FAST, record.mode());
    }

    @Test
    void multipleSources_orderIndependentOfRegistrationOrderWhenExplicitPrioritiesSet() {
        // Selbst wenn die hohe Priorität zuerst registriert wird, muss Priority 10 gewinnen
        TestRecord record = RecordConfigFactory.getDefaultFactory().newLoader()
                .fromResource("/testrecord-override-high.properties", 10)
                .fromResource("/testrecord.properties", 1)
                .load(TestRecord.class);

        assertNotNull(record);
        assertEquals("High Priority Text", record.text());
        assertEquals(9, record.number());
        assertEquals("/override/high/path", record.multiplePathsDeep());
    }

    @Test
    void loadResult_collectsErrorsWhenRequiredFieldIsMissing() {
        Result<TestRecord> result = RecordConfigFactory.getDefaultFactory().newLoader()
                .fromResource("/testrecord-missing-required.properties")
                .loadResult(TestRecord.class);

        assertNotNull(result);
        assertTrue(result.hadErrors(), "Missing @Required component 'active' should record an error");
    }

    @Test
    void loadResult_recordsSetupErrorWhenResourceDoesNotExist() {
        Result<TestRecord> result = RecordConfigFactory.getDefaultFactory().newLoader()
                .fromResource("/does-not-exist-at-all.properties")
                .loadResult(TestRecord.class);

        assertNotNull(result);
        assertTrue(result.hadErrors(), "Non-existent resource should produce a setup error");
    }
}