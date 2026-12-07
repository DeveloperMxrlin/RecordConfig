package mxrlin.config;

import org.junit.jupiter.api.Test;

import java.io.File;

public class RecordConfigTest {

    @Test
    void loadRecord(){

        File file = new File("testrecord.properties");
        RecordConfig recordConfig = new RecordConfig();
        TestRecord testRecord = recordConfig.parse(TestRecord.class, file);

        System.out.println("Parsing finished");
        System.out.println(testRecord.number() + "; " + testRecord.text());

    }

}
