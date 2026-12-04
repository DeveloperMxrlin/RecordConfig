package mxrlin.config.parser;

import mxrlin.config.parser.impl.AbstractParser;
import mxrlin.config.parser.impl.PropertiesParser;

import java.util.HashMap;
import java.util.Map;

public class ParseRegistry {

    private final Map<String, AbstractParser> parserRegistry;

    public ParseRegistry(){
        this.parserRegistry = new HashMap<>();
    }

    public void init(){
        this.parserRegistry.put("properties", new PropertiesParser());
    }

    public AbstractParser getParser(String fileExt){
        return this.parserRegistry.get(fileExt);
    }

}
