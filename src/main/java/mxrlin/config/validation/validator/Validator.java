package mxrlin.config.validation.validator;

import mxrlin.config.error.Result;
import mxrlin.config.parser.ParsedObject;

import java.lang.annotation.Annotation;

public interface Validator<A extends Annotation> {

    /**
     * Might change something or return null or the object it got
     */
    Result<ParsedObject> validate(ParsedObject parsedObject, A annotation);

}
