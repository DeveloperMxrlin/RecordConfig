package mxrlin.config.validation;

import mxrlin.config.parser.ParsedObject;
import mxrlin.config.validation.validator.Validator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.RECORD_COMPONENT,ElementType.FIELD})
public @interface OneOf {
    String[] value() default {};
    boolean ignoreCase() default false;

    class OneOfValidator implements Validator<OneOf> {

        @Override
        public ParsedObject validate(ParsedObject parsedObject, OneOf annotation) {
            if(parsedObject == null) return null;
            if(parsedObject.get() == null) return null;

            String asString = parsedObject.getString();
            for (String s : annotation.value()) {
                if(annotation.ignoreCase()){
                    if(asString.equalsIgnoreCase(s)) return parsedObject;
                }else{
                    if(asString.equals(s)) return parsedObject;
                }
            }

            return null;
        }

    }

}
