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
public @interface Range {
    long min() default Long.MIN_VALUE;

    long max() default Long.MAX_VALUE;

    class RangeValidator implements Validator<Range> {

        @Override
        public Result<ConfigNode> validate(ConfigNode node, FieldProperties fieldProperties, Range annotation) {

            if (node == null) return Result.of(50, "Range: ConfigNode cannot be null");
            if (node.isValue() && node.asValue().get() == null)
                return Result.of(50, "Range: ConfigNode cannot be null");
            if (!node.isValue()) return Result.of(56, "Range: ConfigNode must be a ValueNode");
            if (!node.asValue().getParsedObject().isNumber()) return Result.of(52, node + " must be a number");

            long number = node.asValue().getLong();
            if (number < annotation.min() || number > annotation.max())
                return Result.of(53, node + " is not within range [" + annotation.min() + ";" + annotation.max() + "]");

            return new Result<>(node);
        }
    }

}
