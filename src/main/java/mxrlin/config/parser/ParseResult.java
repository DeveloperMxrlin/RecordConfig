package mxrlin.config.parser;

import mxrlin.config.error.Error;
import mxrlin.config.error.Result;

import java.util.*;

public class ParseResult extends Result<Map<ParsedKey, ParsedObject>> {

    public ParseResult(){
        super(new HashMap<>());
    }

    public ParseResult(Error error){
        super(error);
        this.result = new HashMap<>();
    }

    public ParseResult addObject(ParsedKey key, ParsedObject object){
        this.result.put(key, object);
        return this;
    }
}
