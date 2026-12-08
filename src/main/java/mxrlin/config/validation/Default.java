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
public @interface Default {
    String value() default "";

    class DefaultValidator implements Validator<Default> {

        @Override
        public Result<ParsedObject> validate(ParsedObject parsedObject, Default def) {
            if(parsedObject == null) return Result.of(50, "Default: ParsedObject cannot be null");
            if(parsedObject.get() != null) return new Result<>(parsedObject);

            if(parsedObject.getKey().hasMoreInformation()){
                Class<?> targetType = parsedObject.getKey().asPreParsedKey().getTargetType();
                return new Result<>(new ParsedObject(parsedObject.getKey(), ParsedObject.convert(def.value(), targetType)));
            }
            return new Result<>(new ParsedObject(parsedObject.getKey(), def.value()));
        }
    }
}
