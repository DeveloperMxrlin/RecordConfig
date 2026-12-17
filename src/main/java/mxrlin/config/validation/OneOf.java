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
import java.util.Arrays;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.RECORD_COMPONENT, ElementType.FIELD})
public @interface OneOf {
    String[] value() default {};

    boolean ignoreCase() default false;

    class OneOfValidator implements Validator<OneOf> {

        @Override
        public Result<ConfigNode> validate(ConfigNode node, FieldProperties fieldProperties, OneOf annotation) {
            if (node == null) return Result.of(50, "OneOf: ConfigNode cannot be null");
            if (node.isValue() && node.asValue().get() == null)
                return Result.of(50, "OneOf: ConfigNode cannot be null");
            if (!node.isValue()) return Result.of(56, "OneOf: ConfigNode must be a ValueNode");

            String asString = node.asValue().getString();
            for (String s : annotation.value()) {
                if (annotation.ignoreCase()) {
                    if (asString.equalsIgnoreCase(s)) return new Result<>(node);
                } else {
                    if (asString.equals(s)) return new Result<>(node);
                }
            }

            return Result.of(55, node + " is not one of " + Arrays.toString(annotation.value()));
        }
    }

}
