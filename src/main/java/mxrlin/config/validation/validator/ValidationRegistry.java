/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.validation.validator;

import mxrlin.config.error.ChangeableResult;
import mxrlin.config.error.Error;
import mxrlin.config.error.Result;
import mxrlin.config.parser.ParsedObject;
import mxrlin.config.reflection.FieldProperties;
import mxrlin.config.tree.ConfigNode;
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

    public Result<ConfigNode> validate(ConfigNode node, FieldProperties fieldProperties, Annotation[] annotations) {
        if (annotations == null || annotations.length == 0) return new Result<>(node); // nothing to validate

        ChangeableResult<ConfigNode> result = new ChangeableResult<>();
        ConfigNode current = node;
        for (Annotation annotation : annotations) {
            if (annotation == null) continue;

            Validator<?> validator = getValidator(annotation);
            if (validator == null) continue;

            try {
                current = invokeValidator(validator, current, fieldProperties, annotation);
            } catch (ValidationException e) {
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
    private <A extends Annotation> ConfigNode invokeValidator(Validator<A> validator, ConfigNode current, FieldProperties fieldProperties, Annotation annotation) throws ValidationException {
        Result<ConfigNode> result = validator.validate(current, fieldProperties, (A) annotation);
        if (result.hadErrors()) throw new ValidationException(result);

        return result.getResult();
    }

}
