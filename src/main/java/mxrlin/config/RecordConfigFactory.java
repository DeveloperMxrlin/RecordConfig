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

public class RecordConfigFactory {

    /*
    AppConfig config = ConfigLoader.load(AppConfig.class)
    .fromYaml("config.yml")
    .fromEnv()
    .loadOrThrow(); // wirft eine saubere Exception mit ALLEN Validierungsfehlern auf einmal
     */

    static {
        EditableRegistry<String, AbstractParser> defaultParserRegistry = new EditableRegistry<>();
        defaultParserRegistry.register("properties", new PropertiesParser());
        defaultParserRegistry.register("json", new JsonParser());
        defaultParserRegistry.register("yml", new YamlParser());

        EditableRegistry<Class<? extends Annotation>, Validator<?>> defaultValidationRegistry = new EditableRegistry<>();
        defaultValidationRegistry.register(Default.class, new Default.DefaultValidator());
        defaultValidationRegistry.register(NotBlank.class, new NotBlank.NotBlankValidator());
        defaultValidationRegistry.register(OneOf.class, new OneOf.OneOfValidator());
        defaultValidationRegistry.register(Range.class, new Range.RangeValidator());
        defaultValidationRegistry.register(Required.class, new Required.RequiredValidator());

        DEFAULT_FACTORY = new RecordConfigFactory(NameMaps.CAMELCASE, defaultParserRegistry.immutable(), defaultValidationRegistry.immutable(),
                ErrorHandler.LOG_AND_CONTINUE);
    }

    private static final RecordConfigFactory DEFAULT_FACTORY;

    public static RecordConfigFactory getDefaultFactory() {
        return DEFAULT_FACTORY;
    }

    private final NameMaps defaultFieldNameMap;
    private final Extractor extractor;
    private final Initiator initiator;

    private final Registry<String, AbstractParser> parseRegistry;
    private final Registry<Class<? extends Annotation>, Validator<?>> validationRegistry;
    private final ErrorHandler handler;

    RecordConfigFactory(NameMaps defaultFieldNameMap, Registry<String, AbstractParser> parseRegistry,
                        Registry<Class<? extends Annotation>, Validator<?>> validationRegistry, ErrorHandler handler) {
        this.defaultFieldNameMap = defaultFieldNameMap;
        this.extractor = new Extractor(this);
        this.parseRegistry = parseRegistry;
        this.validationRegistry = validationRegistry;
        this.handler = handler;
        this.initiator = new Initiator(this);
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
