/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.reflection;

import mxrlin.config.RecordConfigFactory;
import mxrlin.config.error.ChangeableResult;
import mxrlin.config.error.Error;
import mxrlin.config.error.Result;
import mxrlin.config.parser.ParsedObject;
import mxrlin.config.tree.ArrayNode;
import mxrlin.config.tree.ConfigNode;
import mxrlin.config.tree.ObjectNode;
import mxrlin.config.tree.ValueNode;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Instantiator {

    private final RecordConfigFactory config;

    public Instantiator(RecordConfigFactory recordConfig) {
        this.config = recordConfig;
    }

    public <T> Result<T> instantiate(Class<T> clazz, List<FieldProperties> fieldSpecs, ObjectNode node) {
        if (clazz.isRecord()) return instantiateRecord(clazz, fieldSpecs, node);
        else return instantiateClass(clazz, fieldSpecs, node);
    }

    private <T> Result<T> instantiateClass(Class<T> clazz, List<FieldProperties> fieldSpecs, ObjectNode objectNode) {

        ChangeableResult<T> result = new ChangeableResult<>();
        try {
            Constructor<T> constructor = clazz.getDeclaredConstructor();
            constructor.setAccessible(true);
            T instance = constructor.newInstance();

            for (FieldProperties spec : fieldSpecs) {

                Object object;
                ConfigNode node = objectNode.find(spec);
                String fieldName = spec.transform(this.config.getDefaultFieldNameMap());

                try {

                    if (node instanceof ValueNode valueNode) {
                        object = valueNode.getParsedObject().as(spec.getType());
                    } else if (node instanceof ArrayNode arrayNode) {
                        object = arrayNode.toObject(spec.getType());
                    } else continue;

                    Field field = clazz.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    field.set(instance, object);
                } catch (Exception e) {
                    result.addError(new Error(700, e.getClass().getName() + " while instantiating "
                            + clazz.getName() + " while setting field '" + fieldName + "'", e));
                }
            }

            result.setResult(instance);
        } catch (ReflectiveOperationException e) {
            result.addError(new Error(701, "Couldnt create instance of " + clazz.getName(), e));
        }
        return result;
    }

    private <T> Result<T> instantiateRecord(Class<T> clazz, List<FieldProperties> fieldProperties, ObjectNode objectNode) {

        ChangeableResult<T> result = new ChangeableResult<>();
        try {
            RecordComponent[] components = clazz.getRecordComponents();
            Class<?>[] paramTypes = new Class<?>[components.length];
            Object[] args = new Object[components.length];

            Map<String, FieldProperties> specByName = new HashMap<>();
            for (FieldProperties spec : fieldProperties) {
                specByName.put(spec.transform(this.config.getDefaultFieldNameMap()), spec);
            }

            for (int i = 0; i < components.length; i++) { // go through every needed component of record

                RecordComponent component = components[i];
                Object object = ParsedObject.defaultValueFor(component.getType());
                try {
                    paramTypes[i] = component.getType();

                    FieldProperties spec = specByName.get(component.getName());

                    if (spec != null) {

                        ConfigNode node = objectNode.find(spec);
                        if (node instanceof ValueNode valueNode) {
                            if (valueNode.getParsedObject() != null)
                                object = valueNode.getParsedObject().as(spec.getType());
                        } else if (node instanceof ArrayNode arrayNode) {
                            object = arrayNode.toObject(spec.getType());
                        }

                    }
                } catch (Exception e) {
                    result.addError(new Error(702, e.getClass().getName() +
                            " while instantiating record class '" + clazz.getName() + "' while setting field '" + component.getName() + "'", e));
                }

                args[i] = object;

            }

            Constructor<T> canonicalConstructor = clazz.getDeclaredConstructor(paramTypes);
            canonicalConstructor.setAccessible(true);
            result.setResult(canonicalConstructor.newInstance(args));

        } catch (ReflectiveOperationException e) {
            result.addError(new Error(703, "Cannot instantiate record class " + clazz.getName(), e));
        }

        return result;

    }


}
