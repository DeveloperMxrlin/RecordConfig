package mxrlin.config;

import mxrlin.config.annotations.FieldScope;
import mxrlin.config.parser.ParsedObject;
import mxrlin.config.reflection.Extractor;
import mxrlin.config.reflection.FieldSpec;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.ParseRegistry;
import mxrlin.config.parser.ParseResult;
import mxrlin.config.parser.ParsedKey;
import mxrlin.config.parser.impl.AbstractParser;
import mxrlin.config.reflection.Initiator;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RecordConfig {

    private final NameMaps DEFAULT_FIELD_NAME_MAP = NameMaps.CAMELCASE;
    private final Extractor extractor = new Extractor();
    private final ParseRegistry parseRegistry = new ParseRegistry();
    private final Initiator initiator;

    {
        this.initiator = new Initiator(this);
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

            Map<ParsedKey, ParsedObject> parsedObjects = parseResult.getParsedObjects();
            return initiator.initiate(clazz, fieldSpecs, parsedObjects);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private List<ParsedKey> fieldsToKeys(List<FieldSpec> fieldSpecs){
        List<ParsedKey> key = new ArrayList<>();
        for (FieldSpec fieldSpec : fieldSpecs) {
            key.add(new ParsedKey(fieldSpecToKey(fieldSpec), fieldSpec.getType()));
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

    public String[] fieldSpecToKey(FieldSpec spec){
        return DEFAULT_FIELD_NAME_MAP.getInstance().toList(spec.getName());
    }

}
