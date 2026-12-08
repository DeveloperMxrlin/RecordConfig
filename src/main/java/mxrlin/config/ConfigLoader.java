package mxrlin.config;

import mxrlin.config.error.Result;
import mxrlin.config.parser.KeyProperties;
import mxrlin.config.reflection.FieldProperties;
import mxrlin.config.tree.ConfigNode;
import mxrlin.config.tree.ObjectNode;

import java.lang.annotation.Annotation;
import java.util.*;

public class ConfigLoader {

    private final RecordConfigFactory factory;
    private final List<Source> sources;

    public ConfigLoader(RecordConfigFactory factory) {
        this.factory = factory;
        this.sources = new ArrayList<>();
    }

    public ConfigLoader fromSource(Source source){
        this.sources.add(source);
        return this;
    }

    public List<Source> getSources() {
        return List.copyOf(sources);
    }

    public RecordConfigFactory getFactory() {
        return factory;
    }

    public <T> T load(Class<T> toCreate){

        List<FieldProperties> fieldSpecs = this.factory.getExtractor().extractFieldSpecs(toCreate);
        List<KeyProperties> keys = fieldsToKeys(fieldSpecs);

        Result<Map<Source, ObjectNode>> parseResult = parseSources(keys);
        if(!parseResult.hasResult() || parseResult.getResult().isEmpty()) {
            this.factory.getErrorHandler().handleErrors(parseResult.getErrors());
            return null; // nothing to process
        }

        ObjectNode objectNode = mergeObjectNodes(parseResult.getResult());
        Result<T> result = this.factory.getInitiator().initiate(toCreate, fieldSpecs, objectNode);

        if(!result.hasResult()) {
            result.collectErrors(parseResult);
            this.factory.getErrorHandler().handleErrors(result.getErrors());
            return null;
        }

        return result.getResult();

    }

    private ObjectNode mergeObjectNodes(Map<Source, ObjectNode> objectNodeMap){

        ObjectNode mergedRoot = new ObjectNode();
        if (objectNodeMap == null || objectNodeMap.isEmpty()) {
            return mergedRoot;
        }

        List<Map.Entry<Source, ObjectNode>> sortedEntries = objectNodeMap.entrySet().stream()
                .filter(entry -> entry.getKey() != null && entry.getValue() != null)
                .sorted(Comparator.comparingInt(entry -> entry.getKey().getPriority()))
                .toList();

        for (Map.Entry<Source, ObjectNode> entry : sortedEntries) {
            mergeObjectInto(mergedRoot, entry.getValue());
        }

        return mergedRoot;

    }

    private void mergeObjectInto(ObjectNode target, ObjectNode source) {
        for (Map.Entry<String, ConfigNode> childEntry : source.getChildren().entrySet()) {
            String key = childEntry.getKey();
            ConfigNode incoming = childEntry.getValue();
            if (incoming == null) {
                continue;
            }

            ConfigNode existing = target.get(key);
            if (existing instanceof ObjectNode existingObj && incoming instanceof ObjectNode incomingObj) {
                mergeObjectInto(existingObj, incomingObj);
            } else {
                target.put(key, incoming);
            }
        }
    }

    public Result<Map<Source, ObjectNode>> parseSources(List<KeyProperties> keyProperties){
        Result<Map<Source, ObjectNode>> totalResult = new Result<>(new HashMap<>());
        for (Source source : this.sources) {
            Result<ObjectNode> parsingResult = parse(source, keyProperties);
            if(parsingResult.hadErrors()) totalResult.collectErrors(parsingResult);
            else totalResult.getResult().put(source, parsingResult.getResult());
        }
        return totalResult;
    }

    private Result<ObjectNode> parse(Source source, List<KeyProperties> keyProperties){
        return this.factory.parseSimple(source, keyProperties);
    }

    private List<KeyProperties> fieldsToKeys(List<FieldProperties> fieldSpecs){
        List<KeyProperties> key = new ArrayList<>();
        for (FieldProperties fieldSpec : fieldSpecs) {
            key.add(new KeyProperties(fieldSpecToKey(fieldSpec), fieldSpec.getType(), fieldSpec.getAnnotations().toArray(new Annotation[0])));
        }
        return key;
    }

    public String[] fieldSpecToKey(FieldProperties spec){
        return spec.getKey();
    }
}
