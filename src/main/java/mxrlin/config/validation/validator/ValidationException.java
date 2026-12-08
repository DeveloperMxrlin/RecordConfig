package mxrlin.config.validation.validator;

import mxrlin.config.error.Result;
import mxrlin.config.parser.ParsedObject;

public class ValidationException extends RuntimeException {

    private Result<ParsedObject> result;

    public ValidationException(Result<ParsedObject> result){
        this.result = result;
        super(result.getErrors().size() + " Validation errors");
    }

    public Result<ParsedObject> getResult() {
        return result;
    }
}
