package mxrlin.config;

import mxrlin.config.extractor.Extractor;
import mxrlin.config.extractor.FieldSpec;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.ParseRegistry;
import mxrlin.config.parser.ParseResult;
import mxrlin.config.parser.ParsedKey;
import mxrlin.config.parser.impl.AbstractParser;

import javax.swing.text.html.parser.Parser;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class RecordConfig {

    private final Extractor extractor = new Extractor();
    private final ParseRegistry parseRegistry = new ParseRegistry();

    {
        parseRegistry.init();
    }

    public <T> T parse(Class<T> clazz, File file){
        List<FieldSpec> fieldSpecs = extractor.extractFieldSpecs(clazz);
        String fileExtension = getFileExtension(file.getName());
        AbstractParser parser = parseRegistry.getParser(fileExtension);

        List<ParsedKey> keys = fieldsToKeys(fieldSpecs);

        try {
            ParseResult parseResult = parser.parseQuick(Files.newInputStream(file.toPath()), keys);
            if(parseResult.isError()) return null;



        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private List<ParsedKey> fieldsToKeys(List<FieldSpec> fieldSpecs){
        List<ParsedKey> key = new ArrayList<>();
        for (FieldSpec fieldSpec : fieldSpecs) {
            key.add(new ParsedKey(NameMaps.CAMELCASE.getInstance().toList(fieldSpec.getName())));
        }
        return key;
    }

    private String getFileExtension(String fileName){
        if(fileName == null ||fileName.isEmpty()) return "";

        int lastSlash = Math.max(fileName.lastIndexOf('/'), fileName.lastIndexOf('\\'));
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot <= lastSlash || lastDot == 0 || lastDot == fileName.length() - 1) {
            return "";
        }

        return fileName.substring(lastDot + 1).toLowerCase();
    }

}
