package mxrlin.config.validation;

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
        public ParsedObject validate(ParsedObject parsedObject, NotBlank annotation) {
            if(parsedObject == null) return null;
            if(parsedObject.get() == null) return null;
            if(parsedObject.getString().isBlank()) return null;

            return parsedObject;
        }
    }

}
