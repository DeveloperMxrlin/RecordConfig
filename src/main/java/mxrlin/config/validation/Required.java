package mxrlin.config.validation;

import mxrlin.config.error.Result;
import mxrlin.config.parser.ParsedObject;
import mxrlin.config.validation.validator.Validator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.RECORD_COMPONENT,ElementType.FIELD})
public @interface Required {

    class RequiredValidator implements Validator<Required> {

        @Override
        public Result<ParsedObject> validate(ParsedObject parsedObject, Required annotation) {
            if(parsedObject == null || parsedObject.get() == null) return Result.of(50, "Required: ParsedObject cannot be null");;
            return new Result<>(parsedObject);
        }
    }

}
