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
public @interface Range {
    long min() default Long.MIN_VALUE;
    long max() default Long.MAX_VALUE;

    class RangeValidator implements Validator<Range> {

        @Override
        public Result<ParsedObject> validate(ParsedObject parsedObject, Range annotation) {
            if(parsedObject == null) return Result.of(50, "RangeValidator: ParsedObject cannot be null");
            if(parsedObject.get() == null) return Result.of(50, "RangeValidator: ParsedObject cannot be null");
            if(!parsedObject.isNumber()) return Result.of(51, parsedObject + " must be a number");

            long number = parsedObject.getLong();
            if(number < annotation.min() || number > annotation.max()) return Result.of(52, parsedObject + " is not within range [" + annotation.min() + ";" + annotation.max() + "]");

            return new Result<>(parsedObject);
        }
    }

}
