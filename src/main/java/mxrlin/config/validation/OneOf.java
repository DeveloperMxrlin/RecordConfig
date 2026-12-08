package mxrlin.config.validation;

import mxrlin.config.error.Result;
import mxrlin.config.parser.ParsedObject;
import mxrlin.config.validation.validator.Validator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.RECORD_COMPONENT,ElementType.FIELD})
public @interface OneOf {
    String[] value() default {};
    boolean ignoreCase() default false;

    class OneOfValidator implements Validator<OneOf> {

        @Override
        public Result<ParsedObject> validate(ParsedObject parsedObject, OneOf annotation) {
            if(parsedObject == null) return Result.of(50, "OneOf: ParsedObject cannot be null");;
            if(parsedObject.get() == null) return Result.of(50, "OneOf: ParsedObject cannot be null");;

            String asString = parsedObject.getString();
            for (String s : annotation.value()) {
                if(annotation.ignoreCase()){
                    if(asString.equalsIgnoreCase(s)) return new Result<>(parsedObject);
                }else{
                    if(asString.equals(s)) return new Result<>(parsedObject);
                }
            }

            return Result.of(52, parsedObject + " is not one of " + Arrays.toString(annotation.value()));
        }

    }

}
