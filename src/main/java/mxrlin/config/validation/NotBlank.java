/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.validation;

import mxrlin.config.error.Result;
import mxrlin.config.parser.ParsedObject;
import mxrlin.config.reflection.FieldProperties;
import mxrlin.config.tree.ConfigNode;
import mxrlin.config.validation.validator.Validator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.RECORD_COMPONENT, ElementType.FIELD})
public @interface NotBlank {

    class NotBlankValidator implements Validator<NotBlank> {

        @Override
        public Result<ConfigNode> validate(ConfigNode node, FieldProperties fieldProperties, NotBlank annotation) {

            if (node == null) return Result.of(50, "NotBlankValidator: ConfigNode cannot be null");
            if (node.isValue() && node.asValue().get() == null)
                return Result.of(50, "NotBlankValidator: ConfigNode cannot be null");
            if (node.isArray() && fieldProperties.getType().isArray() && node.asArray().toObject(fieldProperties.getType()) == null)
                return Result.of(50, "NotBlankValidator: ConfigNode cannot be null");

            if (node.isValue() && node.asValue().getString().isBlank())
                return Result.of(54, node + " must not be blank");

            return new Result<>(node);
        }
    }

}
