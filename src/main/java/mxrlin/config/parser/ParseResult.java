package mxrlin.config.parser;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ParseResult {

    private final int code;
    private final Map<String, ParsedObject> parsedObjects;
    private final String errorMessage;

    public ParseResult(List<ParsedObject> parsedObjects){
        this.code = 0;
        this.parsedObjects = new HashMap<>();
        for (ParsedObject parsedObject : parsedObjects) {
           this.parsedObjects.put(parsedObject.getKey(), parsedObject);
        }
        this.errorMessage = "";
    }

    public ParseResult(int code, String errorMessage){
        this.code = code;
        this.parsedObjects = null;
        this.errorMessage = errorMessage;
    }

    public boolean has(String key){
        return get(key) != null;
    }

    public ParsedObject get(String key){
        return parsedObjects.get(key);
    }

    public Map<String, ParsedObject> getParsedObjects() {
        return Map.copyOf(parsedObjects);
    }

    public boolean isError(){
        return code != 0 || parsedObjects == null;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
