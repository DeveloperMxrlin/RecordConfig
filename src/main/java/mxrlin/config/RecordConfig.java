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
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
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
        return parse(clazz, file.toPath());
    }

    public <T> T parse(Class<T> clazz, URL url){
        try {
            return parse(clazz, Path.of(url.toURI()));
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    public <T> T parse(Class<T> clazz, Path path){
        String fileExt = getFileExtension(path.getFileName().toString());
        AbstractParser parser = parseRegistry.getParser(fileExt);
        try {
            return parse(clazz, Files.newInputStream(path), parser);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public <T> T parse(Class<T>  clazz, InputStream stream, AbstractParser parser){
        List<FieldSpec> fieldSpecs = extractor.extractFieldSpecs(clazz);
        List<ParsedKey> keys = fieldsToKeys(fieldSpecs);

        ParseResult parseResult = parser.parseQuick(stream, keys);
        if(parseResult.isError()) return null;

        Map<ParsedKey, ParsedObject> parsedObjects = parseResult.getParsedObjects();
        return initiator.initiate(clazz, fieldSpecs, parsedObjects);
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
