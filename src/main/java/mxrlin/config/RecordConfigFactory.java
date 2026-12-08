package mxrlin.config;

import mxrlin.config.error.ErrorHandler;
import mxrlin.config.error.Result;
import mxrlin.config.registry.EditableRegistry;
import mxrlin.config.registry.Registry;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.AbstractParser;
import mxrlin.config.parser.KeyProperties;
import mxrlin.config.parser.ParseRegistry;
import mxrlin.config.parser.impl.PropertiesParser;
import mxrlin.config.parser.impl.json.JsonParser;
import mxrlin.config.parser.impl.yaml.YamlParser;
import mxrlin.config.reflection.Extractor;
import mxrlin.config.reflection.Initiator;
import mxrlin.config.tree.ObjectNode;
import mxrlin.config.validation.*;
import mxrlin.config.validation.validator.ValidationRegistry;
import mxrlin.config.validation.validator.Validator;

import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Objects;

public class RecordConfigFactory {

    private static final RecordConfigFactory DEFAULT_FACTORY;
    private static final Registry<String, AbstractParser> DEFAULT_PARSER_REGISTRY;
    private static final Registry<Class<? extends Annotation>, Validator<?>> DEFAULT_VALIDATION_REGISTRY;

    static {
        EditableRegistry<String, AbstractParser> defaultParserRegistry = new EditableRegistry<>();
        defaultParserRegistry.register("properties", new PropertiesParser());
        defaultParserRegistry.register("json", new JsonParser());
        defaultParserRegistry.register("yml", new YamlParser());
        defaultParserRegistry.register("yaml", new YamlParser());
        DEFAULT_PARSER_REGISTRY = defaultParserRegistry.immutable();

        EditableRegistry<Class<? extends Annotation>, Validator<?>> defaultValidationRegistry = new EditableRegistry<>();
        defaultValidationRegistry.register(Default.class, new Default.DefaultValidator());
        defaultValidationRegistry.register(NotBlank.class, new NotBlank.NotBlankValidator());
        defaultValidationRegistry.register(OneOf.class, new OneOf.OneOfValidator());
        defaultValidationRegistry.register(Range.class, new Range.RangeValidator());
        defaultValidationRegistry.register(Required.class, new Required.RequiredValidator());
        DEFAULT_VALIDATION_REGISTRY = defaultValidationRegistry.immutable();

        DEFAULT_FACTORY = new RecordConfigFactory(NameMaps.CAMELCASE, DEFAULT_PARSER_REGISTRY, DEFAULT_VALIDATION_REGISTRY,
                ErrorHandler.LOG_AND_CONTINUE);
    }

    public static RecordConfigFactory getDefaultFactory() {
        return DEFAULT_FACTORY;
    }

    public static Builder builder(){
        return new Builder();
    }

    public static class Builder {

        private NameMaps defaultFieldNameMap = NameMaps.CAMELCASE;
        private ErrorHandler errorHandler = ErrorHandler.LOG_AND_CONTINUE;
        private final EditableRegistry<String, AbstractParser> parseRegistry = new EditableRegistry<>();
        private final EditableRegistry<Class<? extends Annotation>, Validator<?>> validationRegistry = new EditableRegistry<>();

        public Builder defaultFieldNameMap(NameMaps nameMap) {
            this.defaultFieldNameMap = Objects.requireNonNull(nameMap, "nameMap cannot be null");
            return this;
        }

        public Builder errorHandler(ErrorHandler errorHandler) {
            this.errorHandler = Objects.requireNonNull(errorHandler, "errorHandler cannot be null");
            return this;
        }

        public Builder useDefaultParserRegistry() {
            copyFrom(DEFAULT_PARSER_REGISTRY, this.parseRegistry);
            return this;
        }

        public Builder useDefaultValidationRegistry() {
            copyFrom(DEFAULT_VALIDATION_REGISTRY, this.validationRegistry);
            return this;
        }

        public Builder useDefaults() {
            return useDefaultParserRegistry().useDefaultValidationRegistry();
        }

        public Builder addParser(String fileExtension, AbstractParser parser) {
            Objects.requireNonNull(fileExtension, "fileExtension cannot be null");
            Objects.requireNonNull(parser, "parser cannot be null");
            this.parseRegistry.register(fileExtension.toLowerCase(), parser);
            return this;
        }

        public <A extends Annotation> Builder addValidator(Class<A> annotationType, Validator<A> validator) {
            Objects.requireNonNull(annotationType, "annotationType cannot be null");
            Objects.requireNonNull(validator, "validator cannot be null");
            this.validationRegistry.register(annotationType, validator);
            return this;
        }

        public RecordConfigFactory build() {
            return new RecordConfigFactory(
                    this.defaultFieldNameMap,
                    this.parseRegistry.immutable(),
                    this.validationRegistry.immutable(),
                    this.errorHandler
            );
        }

        private static <K, V> void copyFrom(Registry<K, V> source, EditableRegistry<K, V> target) {
            source.getRegistry().forEach(target::register);
        }

    }

    private final NameMaps defaultFieldNameMap;
    private final Extractor extractor;
    private final Initiator initiator;

    private final Registry<String, AbstractParser> parseRegistry;
    private final Registry<Class<? extends Annotation>, Validator<?>> validationRegistry;
    private final ErrorHandler handler;

    private RecordConfigFactory(NameMaps defaultFieldNameMap, Registry<String, AbstractParser> parseRegistry,
                        Registry<Class<? extends Annotation>, Validator<?>> validationRegistry, ErrorHandler handler) {
        this.defaultFieldNameMap = defaultFieldNameMap;
        this.parseRegistry = parseRegistry;
        this.validationRegistry = validationRegistry;
        this.handler = handler;
        this.initiator = new Initiator(this);
        this.extractor = new Extractor(this);
    }

    public Result<ObjectNode> parseSimple(Source source, List<KeyProperties> keyProperties){
        AbstractParser parser = this.parseRegistry.get(source.getFileExt());
        if(parser == null) return Result.of(2, "Parser of file type " + source.getFileExt() + " not found");
        return parser.parse(source, keyProperties);
    }

    public ConfigLoader newLoader(){
        return new ConfigLoader(this);
    }

    public NameMaps getDefaultFieldNameMap() {
        return defaultFieldNameMap;
    }

    public Extractor getExtractor() {
        return extractor;
    }

    public Registry<String, AbstractParser> getParseRegistry() {
        return parseRegistry;
    }

    public Registry<Class<? extends Annotation>, Validator<?>> getValidationRegistry() {
        return validationRegistry;
    }

    public ErrorHandler getErrorHandler() {
        return handler;
    }

    public Initiator getInitiator() {
        return initiator;
    }
}
