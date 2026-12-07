package mxrlin.config;

import org.junit.jupiter.api.Test;

public class RecordConfigTest {

    @Test
    void loadRecord(){

        RecordConfig recordConfig = new RecordConfig();
        TestRecord testRecord = recordConfig.parse(TestRecord.class, RecordConfigTest.class.getResource("/testrecord.properties"));

        System.out.println("Parsing finished");
        System.out.println(testRecord.number() + "; " + testRecord.text());

        System.out.println(testRecord.active());
        System.out.println(testRecord.multiplePathsDeep());
    }

}
