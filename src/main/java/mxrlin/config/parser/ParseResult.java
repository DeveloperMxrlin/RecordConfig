package mxrlin.config.parser;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ParseResult {

    // codes over 100 include exception
    private final int code;
    private final Map<ParsedKey, ParsedObject> parsedObjects;
    private final String errorMessage;
    private final Throwable exception;

    public ParseResult(List<ParsedObject> parsedObjects){
        this.code = 0;
        this.parsedObjects = new HashMap<>();
        for (ParsedObject parsedObject : parsedObjects) {
           this.parsedObjects.put(parsedObject.getKey(), parsedObject);
        }
        this.errorMessage = "";
        this.exception = null;
    }

    public ParseResult(int code, String errorMessage){
        this.code = code;
        this.parsedObjects = null;
        this.errorMessage = errorMessage;
        this.exception = null;
    }

    public ParseResult(int code, String errorMessage, Throwable exception){
        this.code = code;
        this.parsedObjects = null;
        this.errorMessage = errorMessage;
        this.exception = exception;
    }

    public boolean has(String key){
        return get(key) != null;
    }

    public ParsedObject get(String key){
        return parsedObjects.get(key);
    }

    public Map<ParsedKey, ParsedObject> getParsedObjects() {
        return Map.copyOf(parsedObjects);
    }

    public boolean isError(){
        return code != 0 || exception != null || parsedObjects == null;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Throwable getException() {
        return exception;
    }
}
