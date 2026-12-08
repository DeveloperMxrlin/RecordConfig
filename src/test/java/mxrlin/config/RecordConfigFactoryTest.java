package mxrlin.config;

import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class RecordConfigFactoryTest {

    @Test
    void loadProperties(){

        try {
            TestRecord record = RecordConfigFactory.getDefaultFactory().newLoader()
                    .fromSource(new Source(Path.of(RecordConfigFactoryTest.class.getResource("/testrecord.properties").toURI()), 1))
                    .load(TestRecord.class);

            assertNotNull(record);
            assertEquals("Hello Config", record.text());
            assertEquals(7, record.number());
            assertTrue(record.active());
            assertEquals("dev", record.environment());
            assertEquals("/var/lib/app/data", record.multiplePathsDeep());
            assertArrayEquals(new int[]{8080, 8443, 9090}, record.ports());
            assertEquals(TestRecord.SampleMode.FAST, record.mode());
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }

    }

}
