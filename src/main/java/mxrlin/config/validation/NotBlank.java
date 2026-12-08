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
public @interface NotBlank {

    class NotBlankValidator implements Validator<NotBlank> {

        @Override
        public Result<ParsedObject> validate(ParsedObject parsedObject, NotBlank annotation) {
            if(parsedObject == null) return Result.of(50, "NotBlankValidator: ParsedObject cannot be null");;
            if(parsedObject.get() == null) return Result.of(50, "NotBlankValidator: ParsedObject cannot be null");;
            if(parsedObject.getString().isBlank()) return Result.of(53, parsedObject + " must not be blank");

            return new Result<>(parsedObject);
        }
    }

}
