package mxrlin.config.validation.validator;

import mxrlin.config.error.ChangeableResult;
import mxrlin.config.error.Error;
import mxrlin.config.error.Result;
import mxrlin.config.parser.ParsedObject;
import mxrlin.config.validation.*;

import java.lang.annotation.Annotation;
import java.util.HashMap;
import java.util.Map;

public class ValidationRegistry {

    private final Map<Class<? extends Annotation>, Validator<?>> validators = new HashMap<>();

    {
        validators.put(Default.class, new Default.DefaultValidator());
        validators.put(NotBlank.class, new NotBlank.NotBlankValidator());
        validators.put(OneOf.class, new OneOf.OneOfValidator());
        validators.put(Range.class, new Range.RangeValidator());
        validators.put(Required.class, new Required.RequiredValidator());
    }

    public Result<ParsedObject> validate(ParsedObject object, Annotation[] annotations) {
        if (annotations == null || annotations.length == 0) return new Result<>(object); // nothing to validate

        ChangeableResult<ParsedObject> result = new ChangeableResult<>();
        ParsedObject current = object;
        for (Annotation annotation : annotations) {
            if (annotation == null) continue;

            Validator<?> validator = getValidator(annotation);
            if (validator == null) continue;

            try{
                current = invokeValidator(validator, current, annotation);
            }catch (ValidationException e){
                for (Error error : e.getResult().getErrors()) {
                    result.addError(error);
                }
            }
        }
        result.setResult(current);
        return result;
    }

    @SuppressWarnings("unchecked")
    private <A extends Annotation> Validator<A> getValidator(Annotation annotation) {
        return (Validator<A>) validators.get(annotation.annotationType());
    }

    @SuppressWarnings("unchecked")
    private <A extends Annotation> ParsedObject invokeValidator(Validator<A> validator, ParsedObject current, Annotation annotation) throws ValidationException {
        Result<ParsedObject> result = validator.validate(current, (A) annotation);
        if(result.hadErrors()) throw new ValidationException(result);

        return result.getResult();
    }

}
