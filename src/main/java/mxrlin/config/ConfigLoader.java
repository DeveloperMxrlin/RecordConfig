/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config;

import mxrlin.config.error.ChangeableResult;
import mxrlin.config.error.Error;
import mxrlin.config.error.Result;
import mxrlin.config.parser.AbstractParser;
import mxrlin.config.reflection.FieldProperties;
import mxrlin.config.tree.ArrayNode;
import mxrlin.config.tree.ConfigNode;
import mxrlin.config.tree.ObjectNode;
import mxrlin.config.tree.ValueNode;
import mxrlin.config.validation.validator.Validator;

import java.io.File;
import java.lang.annotation.Annotation;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.*;

public class ConfigLoader {

    private final RecordConfigFactory factory;
    private final List<Source> sources;
    private final Result<Void> setupErrors;

    public ConfigLoader(RecordConfigFactory factory) {
        this.factory = factory;
        this.sources = new ArrayList<>();
        this.setupErrors = new ChangeableResult<>();
    }

    private int nextPriority() {
        return this.sources.size() + 1;
    }

    private void addSetupError(Error error) {
        setupErrors.addError(error);
    }

    public ConfigLoader fromFile(File file) {
        return fromFile(file, nextPriority());
    }

    public ConfigLoader fromFile(File file, int priority) {
        if (file == null) {
            addSetupError(new Error(12, "File cannot be null"));
            return this;
        }
        return fromSource(file.toPath(), priority);
    }

    public ConfigLoader fromResource(String resource) {
        return fromResource(resource, nextPriority());
    }

    public ConfigLoader fromResource(String resource, int priority) {
        if (resource == null || resource.isBlank()) {
            addSetupError(new Error(13, "Resource path cannot be null or blank"));
            return this;
        }
        URL url = ConfigLoader.class.getResource(resource);
        if (url == null) {
            addSetupError(new Error(14, "Resource not found: " + resource));
            return this;
        }
        return fromSource(url, priority);
    }

    public ConfigLoader fromClasspath(String resourcePath) {
        return fromClasspath(resourcePath, nextPriority());
    }

    public ConfigLoader fromClasspath(String resourcePath, int priority) {
        if (resourcePath == null || resourcePath.isBlank()) {
            addSetupError(new Error(15, "Classpath resource cannot be null or blank"));
            return this;
        }
        String normalized = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        ClassLoader cl = Optional.ofNullable(Thread.currentThread().getContextClassLoader())
                .orElse(ConfigLoader.class.getClassLoader());
        URL url = cl.getResource(normalized);
        if (url == null) {
            addSetupError(new Error(16, "Classpath resource not found: " + resourcePath));
            return this;
        }
        return fromSource(url, priority);
    }

    public ConfigLoader fromSource(URL url) {
        return fromSource(url, nextPriority());
    }

    public ConfigLoader fromSource(URL url, int priority) {
        if (url == null) {
            addSetupError(new Error(11, "URL cannot be null"));
            return this;
        }
        try {
            return fromSource(Path.of(url.toURI()), priority);
        } catch (URISyntaxException e) {
            addSetupError(new Error(110, "Error while transforming URL to Path", e));
            return this;
        }
    }

    public ConfigLoader fromSource(String path, String... more) {
        return fromSource(nextPriority(), path, more);
    }

    public ConfigLoader fromSource(int priority, String path, String... more) {
        if (path == null) {
            addSetupError(new Error(17, "Path string cannot be null"));
            return this;
        }
        return fromSource(Path.of(path, more), priority);
    }

    public ConfigLoader fromSource(Path path) {
        return fromSource(path, nextPriority());
    }

    public ConfigLoader fromSource(Path path, int priority) {
        if (path == null) {
            addSetupError(new Error(18, "Path cannot be null"));
            return this;
        }
        return fromSource(new Source(path, priority));
    }

    public ConfigLoader fromSource(Source source) {
        if (source == null) addSetupError(new Error(10, "Source cannot be null"));
        this.sources.add(source);
        return this;
    }

    public List<Source> getSources() {
        return List.copyOf(sources);
    }

    public RecordConfigFactory getFactory() {
        return factory;
    }

    /**
     * Loads a configuration and returns the created object.
     *
     * @throws ConfigLoaderException if loading reports errors or does not produce an object, regardless of whether
     *                                the configured error handler continues
     */
    public <T> T load(Class<T> toCreate) {
        Result<T> result = loadResult(toCreate);
        if (result.hadErrors()) throw new ConfigLoaderException(result.getErrors());
        if (!result.hasResult()) throw new ConfigLoaderException(new Error(39, "No configuration result was produced"));
        return result.getResult();
    }

    /**
     * Loads a configuration while retaining all errors reported during processing. When the configured error handler
     * continues, the result may contain both errors and an instantiated value; {@link Result#hasResult()} only
     * indicates that a value was created, not that it is error-free.
     */
    public <T> Result<T> loadResult(Class<T> toCreate) {

        ChangeableResult<T> totalResult = new ChangeableResult<>();

        if (handleErrors(totalResult, setupErrors, "Setup")) return totalResult;

        List<FieldProperties> fieldSpecs = this.factory.getExtractor().extractFieldSpecs(toCreate);

        Result<Map<Source, ObjectNode>> parseResult = parseSources(fieldSpecs);
        if (handleErrors(totalResult, parseResult, "Parsing")) return totalResult;
        if (!parseResult.hasResult() || parseResult.getResult().isEmpty()) {
            return totalResult.addError(new Error(38, "ParseResult is null or empty")); // nothing to process
        }

        ObjectNode root = mergeObjectNodes(parseResult.getResult());
        root = expandByNeededNullValues(root, fieldSpecs);

        for (FieldProperties fieldSpec : fieldSpecs) {
            Annotation[] annotations = fieldSpec.getAnnotations().toArray(new Annotation[0]);
            ConfigNode objectNode = root.find(fieldSpec);

            Result<ConfigNode> validationResult = validateNode(objectNode, fieldSpec, annotations);
            if (handleErrors(totalResult, validationResult, "Validating '"
                    + fieldSpec.transform(this.factory.getDefaultFieldNameMap()) + "'"))
                return totalResult;

            if (objectNode == null) continue;

            ConfigNode newObjectNode = validationResult.getResult();
            ConfigNode parent = objectNode.getParent();

            if (newObjectNode == null) newObjectNode = new ValueNode(parent, objectNode.getSegment(), null);

            if (parent instanceof ObjectNode parentObj && objectNode.getSegment() != null) {
                parentObj.put(objectNode.getSegment(), newObjectNode);
            } else if (parent instanceof ArrayNode parentArray && objectNode.getSegment() != null) {
                try {
                    int index = Integer.parseInt(objectNode.getSegment());
                    parentArray.set(index, newObjectNode);
                } catch (NumberFormatException _) {
                }
            }

        }

        Result<T> instantiatingResult = this.factory.getInstantiator().instantiate(toCreate, fieldSpecs, root);

        if (handleErrors(totalResult, instantiatingResult, "Instantiation")) return totalResult;

        totalResult.setResult(instantiatingResult.getResult());
        return totalResult;
    }

    private boolean handleErrors(Result<?> totalResult, Result<?> subResult, String subPrefix) {

        if (!subResult.hadErrors()) return false;

        totalResult.collectErrors(subPrefix, subResult);
        boolean abort = false;
        for (Error error : totalResult.getErrors()) {
            if (!error.isHandled()) {
                error.markHandled();
                if (this.factory.getErrorHandler().handleError(error)) abort = true;
            }
        }
        return abort;
    }

    private Result<ConfigNode> validateNode(ConfigNode node, FieldProperties fieldProperties, Annotation[] annotations) {
        if (annotations == null || annotations.length == 0) return new Result<>(node); // nothing to validate

        ChangeableResult<ConfigNode> result = new ChangeableResult<>();
        ConfigNode current = node;
        for (Map.Entry<Annotation, Validator<?>> annotationValidatorEntry : getValidators(annotations)) {
            Validator<?> validator = annotationValidatorEntry.getValue();
            Result<ConfigNode> validationResult = invokeValidator(validator, current, fieldProperties, annotationValidatorEntry.getKey());
            if (validationResult.hadErrors()) result.collectErrors(validator.getClass().getName(), validationResult);
            current = validationResult.getResult();
        }
        result.setResult(current);
        return result;
    }

    @SuppressWarnings("unchecked")
    private <A extends Annotation> Result<ConfigNode> invokeValidator(Validator<A> validator, ConfigNode current, FieldProperties fieldProperties, Annotation annotation) {
        return validator.validate(current, fieldProperties, (A) annotation);
    }

    private List<Map.Entry<Annotation, Validator<?>>> getValidators(Annotation[] annotations) {
        List<Map.Entry<Annotation, Validator<?>>> entries = new ArrayList<>();
        for (Annotation annotation : annotations) {
            if (annotation == null) {
                continue;
            }
            Validator<?> validator = this.factory.getValidationRegistry().get(annotation.annotationType());
            if (validator != null) {
                entries.add(Map.entry(annotation, validator));
            }
        }

        return entries.stream()
                .sorted(Comparator.comparingInt((Map.Entry<Annotation, Validator<?>> entry) -> entry.getValue().priority()).reversed())
                .toList();
    }

    /**
     * if there is a field but no config path to it set it to null
     */
    private ObjectNode expandByNeededNullValues(ObjectNode root, List<FieldProperties> properties) {
        if (root == null || properties == null) {
            return root;
        }

        for (FieldProperties property : properties) {
            if (property == null) {
                continue;
            }

            ConfigNode node = root.find(property);
            if (node != null) {
                continue;
            }

            String[] keys = property.getKey();
            if (keys == null || keys.length == 0) {
                continue;
            }

            String leafName = keys[keys.length - 1];
            ConfigNode parent = ensureParent(root, keys);

            if (parent instanceof ObjectNode parentObj) {
                if (!parentObj.has(leafName)) {
                    parentObj.put(leafName, new ValueNode(parentObj, leafName, null));
                }
            } else if (parent instanceof ArrayNode arrayNode) {
                String indexSegment = String.valueOf(arrayNode.size());
                arrayNode.add(new ValueNode(arrayNode, indexSegment, null));
            }
        }

        return root;
    }

    private ConfigNode ensureParent(ObjectNode root, String[] keys) {
        ConfigNode current = root;
        for (int i = 0; i < keys.length - 1; i++) {
            String segment = keys[i];
            if (current instanceof ObjectNode currentObj) {
                ConfigNode next = currentObj.get(segment);
                if (next == null) {
                    ObjectNode created = new ObjectNode(currentObj, segment);
                    currentObj.put(segment, created);
                    current = created;
                } else {
                    current = next;
                }
            } else if (current instanceof ArrayNode currentArr) {
                try {
                    int idx = Integer.parseInt(segment);
                    if (idx >= 0 && idx < currentArr.size()) {
                        current = currentArr.get(idx);
                    } else {
                        return null;
                    }
                } catch (NumberFormatException e) {
                    return null;
                }
            } else {
                return null;
            }
        }
        return current;
    }

    private ObjectNode mergeObjectNodes(Map<Source, ObjectNode> objectNodeMap) {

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

    public Result<Map<Source, ObjectNode>> parseSources(List<FieldProperties> fieldProperties) {
        Result<Map<Source, ObjectNode>> totalResult = new Result<>(new HashMap<>());
        for (Source source : this.sources) {
            Result<ObjectNode> parsingResult = parse(source, fieldProperties);
            if (parsingResult.hadErrors()) totalResult.collectErrors("Parsing " + source, parsingResult);
            totalResult.getResult().put(source, parsingResult.getResult());
        }
        return totalResult;
    }

    private Result<ObjectNode> parse(Source source, List<FieldProperties> fieldProperties) {
        AbstractParser parser = this.factory.getParseRegistry().get(source.getFileExt());
        if (parser == null) return Result.of(2, "Parser of file type " + source.getFileExt() + " not found");
        return parser.parse(source, fieldProperties);
    }

}
