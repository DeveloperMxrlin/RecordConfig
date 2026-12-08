package mxrlin.config;

import mxrlin.config.error.ErrorHandler;
import mxrlin.config.error.Result;
import mxrlin.config.parser.*;
import mxrlin.config.reflection.Extractor;
import mxrlin.config.reflection.FieldProperties;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.AbstractParser;
import mxrlin.config.reflection.Initiator;
import mxrlin.config.tree.ArrayNode;
import mxrlin.config.tree.ConfigNode;
import mxrlin.config.tree.ObjectNode;
import mxrlin.config.tree.ValueNode;
import mxrlin.config.validation.validator.ValidationRegistry;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@Deprecated
public class RecordConfig {

    /*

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
        List<FieldProperties> fieldSpecs = extractor.extractFieldSpecs(clazz);
        List<KeyProperties> keys = fieldsToKeys(fieldSpecs);

        Result<ObjectNode> parseResult = parser.parse(stream, keys);
        if(handleResultErrors(parseResult)) return null;

        ObjectNode root = parseResult.getResult();
        if(root == null) return null;

        Map<ParsedKey, ParsedObject> flatMapOfFields = new HashMap<>(); // TODO implement tree structure here instead of flatmapping ?

        for (FieldProperties fieldSpec : fieldSpecs) {
            ParsedKey key = new KeyProperties(fieldSpecToKey(fieldSpec), fieldSpec.getType(), fieldSpec.getAnnotations().toArray(new Annotation[0]));

            ConfigNode objectNode = root.find(key);
            ParsedObject object;

            if (objectNode instanceof ValueNode valueNode) {
                object = valueNode.getParsedObject();
            } else if (objectNode instanceof ArrayNode arrayNode) {
                object = new ParsedObject(key,  arrayNodeToObject(arrayNode, fieldSpec.getType()));
            } else {
                object = new ParsedObject(key, null);
            }

            Annotation[] validators = fieldSpec.getAnnotations().toArray(new Annotation[0]);

            Result<ParsedObject> validationResult = validationRegistry.validate(object, validators);
            if(handleResultErrors(validationResult)) return null;

            ParsedObject updated = validationResult.getResult();
            flatMapOfFields.put(key, updated);

        }

        Result<T> instantiationResult = initiator.initiate(clazz, fieldSpecs, flatMapOfFields);

        if(handleResultErrors(instantiationResult)) return null;
        return instantiationResult.getResult();
    }

    private Object arrayNodeToObject(ArrayNode arrayNode, Class<?> targetType){
        List<ConfigNode> children = arrayNode.getItems();
        if(children == null || children.isEmpty()) return ParsedObject.defaultValueFor(targetType);

        String[] strings = new String[children.size()];
        for (int i = 0; i < children.size(); i++) {
            if (children.get(i) instanceof ValueNode vn) {
                strings[i] = vn.getParsedObject().getString();
            }
        }

        return ParsedObject.convert(Arrays.toString(strings), targetType);

    }

    private boolean handleResultErrors(Result<?> result){
        return result.hadErrors() && handler != null && !handler.handleErrors(result.getErrors());
    }

    private List<KeyProperties> fieldsToKeys(List<FieldProperties> fieldSpecs){
        List<KeyProperties> key = new ArrayList<>();
        for (FieldProperties fieldSpec : fieldSpecs) {
            key.add(new KeyProperties(fieldSpecToKey(fieldSpec), fieldSpec.getType(), fieldSpec.getAnnotations().toArray(new Annotation[0])));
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

    public String[] fieldSpecToKey(FieldProperties spec){
        return spec.getKey();
    }

    public ParseRegistry getParseRegistry() {
        return parseRegistry;
    }

     */
}
