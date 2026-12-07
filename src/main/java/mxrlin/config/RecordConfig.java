package mxrlin.config;

import mxrlin.config.error.ErrorHandler;
import mxrlin.config.error.Result;
import mxrlin.config.parser.*;
import mxrlin.config.reflection.Extractor;
import mxrlin.config.reflection.FieldSpec;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.impl.AbstractParser;
import mxrlin.config.reflection.Initiator;
import mxrlin.config.validation.validator.ValidationException;
import mxrlin.config.validation.validator.ValidationRegistry;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecordConfig {

    private final NameMaps DEFAULT_FIELD_NAME_MAP = NameMaps.CAMELCASE;
    private final Extractor extractor = new Extractor();
    private final ParseRegistry parseRegistry = new ParseRegistry();
    private final ValidationRegistry validationRegistry = new ValidationRegistry();
    private final ErrorHandler handler = ErrorHandler.LOG_AND_CONTINUE;
    private final Initiator initiator;

    {
        this.initiator = new Initiator(this);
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

    public <T> T parse(Class<T> clazz, InputStream stream, AbstractParser parser){
        List<FieldSpec> fieldSpecs = extractor.extractFieldSpecs(clazz);
        List<PreParsedKey> keys = fieldsToKeys(fieldSpecs);

        ParseResult parseResult = parser.parse(stream, keys);
        if(handleResultErrors(parseResult)) return null;

        Map<ParsedKey, ParsedObject> parsedObjects = new HashMap<>(parseResult.getResult());
        System.out.println("ParsedObjects: " + parsedObjects);
        if(parsedObjects.isEmpty()) return null;

        System.out.println("Validating");

        for (FieldSpec fieldSpec : fieldSpecs) {
            ParsedKey key = new ParsedKey(fieldSpecToKey(fieldSpec));

            ParsedObject object = parsedObjects.get(key);
            if(object == null) object = new ParsedObject(key, null);

            Annotation[] validators = fieldSpec.getAnnotations().toArray(new Annotation[0]);

            Result<ParsedObject> validationResult = validationRegistry.validate(object, validators);
            if(handleResultErrors(validationResult)) return null;

            ParsedObject updated = validationResult.getResult();
            parsedObjects.replace(key, updated);

        }

        /*
        for (Map.Entry<ParsedKey, ParsedObject> entry : parsedObjects.entrySet()) {

            if(!entry.getKey().hasMoreInformation()) continue; // nothing to validate
            Annotation[] validators = entry.getKey().asPreParsedKey().getValidators();

            Result<ParsedObject> validationResult = validationRegistry.validate(entry.getValue(), validators);
            if(handleResultErrors(validationResult)) return null;

            ParsedObject updated = validationResult.getResult();
            parsedObjects.replace(entry.getKey(), updated);


            ParsedObject updated = null;
            try{
                if(!entry.getKey().hasMoreInformation()) continue; // doesnt have any validator annotations
                Annotation[] validators = entry.getKey().asPreParsedKey().getValidators();

                updated = validationRegistry.validate(entry.getValue(), validators); // process result coming from validator TODO
            }catch (ValidationException e){
                System.err.println("Validation error: " + e.getMessage());
            }
            parsedObjects.replace(entry.getKey(), entry.getValue(), updated);


        }

         */

        System.out.println("Initating");

        Result<T> instantiationResult = initiator.initiate(clazz, fieldSpecs, parsedObjects);

        if(handleResultErrors(instantiationResult)) return null;
        return instantiationResult.getResult();
    }

    private boolean handleResultErrors(Result<?> result){
        return result.hadErrors() && handler != null && !handler.handleErrors(result.getErrors());
    }

    private List<PreParsedKey> fieldsToKeys(List<FieldSpec> fieldSpecs){
        List<PreParsedKey> key = new ArrayList<>();
        for (FieldSpec fieldSpec : fieldSpecs) {
            key.add(new PreParsedKey(fieldSpecToKey(fieldSpec), fieldSpec.getType(), fieldSpec.getAnnotations().toArray(new Annotation[0])));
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

    public ParseRegistry getParseRegistry() {
        return parseRegistry;
    }
}
