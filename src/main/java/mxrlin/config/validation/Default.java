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
import mxrlin.config.tree.ArrayNode;
import mxrlin.config.tree.ConfigNode;
import mxrlin.config.tree.ValueNode;
import mxrlin.config.validation.validator.Validator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Array;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.RECORD_COMPONENT, ElementType.FIELD})
public @interface Default {
    String value() default "";

    class DefaultValidator implements Validator<Default> {

        @Override
        public int priority() {
            return Integer.MAX_VALUE; // if anything is null first set it to default then validate other
        }

        @Override
        public Result<ConfigNode> validate(ConfigNode node, FieldProperties fieldProperties, Default def) {
            if (node != null) {
                if (node instanceof ValueNode valueNode) {
                    if (valueNode.getParsedObject() != null && valueNode.get() != null) return new Result<>(valueNode);
                } else if (node instanceof ArrayNode arrayNode) {
                    if (arrayNode.toObject(fieldProperties.getType()) != null) return new Result<>(arrayNode);
                }
            }

            Class<?> targetType = fieldProperties.getType();
            Object defaultConverted = ParsedObject.convert(def.value(), targetType);

            if (targetType.isArray())
                return new Result<>(objectToArrayNode(node.getParent(), node.getSegment(), defaultConverted));
            else return new Result<>(new ValueNode(node.getParent(), node.getSegment(), defaultConverted));
        }

        private ArrayNode objectToArrayNode(ConfigNode parent, String segment, Object array) {

            ArrayNode arrayNode = new ArrayNode(parent, segment);
            int length = Array.getLength(array);
            for (int i = 0; i < length; i++) {
                Object element = Array.get(array, i);
                arrayNode.add(new ValueNode(arrayNode, String.valueOf(i), element));
            }
            return arrayNode;
        }

    }
}
