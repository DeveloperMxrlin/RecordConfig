package mxrlin.config;

import mxrlin.config.error.ChangeableResult;
import mxrlin.config.error.Error;
import mxrlin.config.error.Result;
import mxrlin.config.parser.KeyProperties;
import mxrlin.config.reflection.FieldProperties;
import mxrlin.config.tree.ConfigNode;
import mxrlin.config.tree.ObjectNode;

import java.io.File;
import java.lang.annotation.Annotation;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.*;

public class ConfigLoader {

    private final RecordConfigFactory factory;
    private final List<Source> sources;
    private final Result<?> setupErrors;

    public ConfigLoader(RecordConfigFactory factory) {
        this.factory = factory;
        this.sources = new ArrayList<>();
        this.setupErrors = new Result<>(null);
    }

    private int nextPriority(){
        return this.sources.size()+1;
    }

    public ConfigLoader fromFile(File file) {
        return fromFile(file, nextPriority());
    }

    public ConfigLoader fromFile(File file, int priority) {
        if (file == null) {
            this.setupErrors.addError(new Error(52, "File cannot be null"));
            return this;
        }
        return fromSource(file.toPath(), priority);
    }

    public ConfigLoader fromResource(String resource) {
        return fromResource(resource, nextPriority());
    }

    public ConfigLoader fromResource(String resource, int priority) {
        if (resource == null || resource.isBlank()) {
            this.setupErrors.addError(new Error(53, "Resource path cannot be null or blank"));
            return this;
        }
        URL url = ConfigLoader.class.getResource(resource);
        if (url == null) {
            this.setupErrors.addError(new Error(54, "Resource not found: " + resource));
            return this;
        }
        return fromSource(url, priority);
    }

    public ConfigLoader fromClasspath(String resourcePath) {
        return fromClasspath(resourcePath, nextPriority());
    }

    public ConfigLoader fromClasspath(String resourcePath, int priority) {
        if (resourcePath == null || resourcePath.isBlank()) {
            this.setupErrors.addError(new Error(55, "Classpath resource cannot be null or blank"));
            return this;
        }
        String normalized = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        ClassLoader cl = Optional.ofNullable(Thread.currentThread().getContextClassLoader())
                .orElse(ConfigLoader.class.getClassLoader());
        URL url = cl.getResource(normalized);
        if (url == null) {
            this.setupErrors.addError(new Error(56, "Classpath resource not found: " + resourcePath));
            return this;
        }
        return fromSource(url, priority);
    }

    public ConfigLoader fromSource(URL url) {
        return fromSource(url, nextPriority());
    }

    public ConfigLoader fromSource(URL url, int priority) {
        if (url == null) {
            this.setupErrors.addError(new Error(51, "URL cannot be null"));
            return this;
        }
        try {
            return fromSource(Path.of(url.toURI()), priority);
        } catch (URISyntaxException e) {
            this.setupErrors.addError(new Error(500, "Error while transforming URL to Path", e));
            return this;
        }
    }

    public ConfigLoader fromSource(String path, String... more) {
        return fromSource(nextPriority(), path, more);
    }

    public ConfigLoader fromSource(int priority, String path, String... more) {
        if (path == null) {
            this.setupErrors.addError(new Error(57, "Path string cannot be null"));
            return this;
        }
        return fromSource(Path.of(path, more), priority);
    }

    public ConfigLoader fromSource(Path path) {
        return fromSource(path, nextPriority());
    }

    public ConfigLoader fromSource(Path path, int priority) {
        if (path == null) {
            this.setupErrors.addError(new Error(58, "Path cannot be null"));
            return this;
        }
        return fromSource(new Source(path, priority));
    }

    public ConfigLoader fromSource(Source source){
        if(source == null) this.setupErrors.addError(new Error(50, "Source cannot be null"));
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
        Result<T> result = loadResult(toCreate);
        if(result.hadErrors()) this.factory.getErrorHandler().handleErrors(result.getErrors());
        return result.getResult();
    }

    public <T> Result<T> loadResult(Class<T> toCreate){

        ChangeableResult<T> totalResult = new ChangeableResult<>();
        totalResult.collectErrors(setupErrors);

        List<FieldProperties> fieldSpecs = this.factory.getExtractor().extractFieldSpecs(toCreate);
        List<KeyProperties> keys = fieldsToKeys(fieldSpecs);

        Result<Map<Source, ObjectNode>> parseResult = parseSources(keys);
        if(parseResult.hadErrors()){
            totalResult.collectErrors(parseResult);
        }
        if(!parseResult.hasResult() || parseResult.getResult().isEmpty()) {
            return totalResult; // nothing to process
        }

        ObjectNode objectNode = mergeObjectNodes(parseResult.getResult());
        Result<T> result = this.factory.getInitiator().initiate(toCreate, fieldSpecs, objectNode);

        if(result.hadErrors()){
            totalResult.collectErrors(result);
        }
        totalResult.setResult(result.getResult());
        return result;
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
