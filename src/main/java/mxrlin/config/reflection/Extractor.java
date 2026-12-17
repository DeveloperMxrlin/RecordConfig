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
import mxrlin.config.validation.validator.FieldScopeMask;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;

/**
 * Extracts needed values from a class or record
 */
public class Extractor {

    private RecordConfigFactory factory;

    public Extractor(RecordConfigFactory factory) {
        this.factory = factory;
    }

    public List<FieldProperties> extractFieldSpecs(Class<?> clazz) {
        if (clazz.isRecord()) {
            return extractFieldSpecsFromRecord(clazz);
        } else {
            return extractFieldSpecsFromClass(clazz);
        }
    }

    public List<FieldProperties> extractFieldSpecsFromRecord(Class<?> recordClazz) {
        if (!recordClazz.isRecord()) return List.of();
        int mask = FieldScopeMask.fromClass(recordClazz);
        RecordComponent[] components = recordClazz.getRecordComponents();
        List<FieldProperties> res = new ArrayList<>();

        for (RecordComponent component : components) {
            try {
                Field f = recordClazz.getDeclaredField(component.getName());
                if (!FieldScopeMask.matchesRecord(mask, f, component)) continue;
                res.add(new FieldProperties(f, factory));
            } catch (NoSuchFieldException ignored) {
            }
        }
        return res;
    }

    public List<FieldProperties> extractFieldSpecsFromClass(Class<?> clazz) {
        int scopeMask = FieldScopeMask.fromClass(clazz);
        Field[] fields = clazz.getDeclaredFields();
        List<FieldProperties> res = new ArrayList<>();
        for (Field field : fields) {
            int modifiers = field.getModifiers();
            if (field.isSynthetic() || Modifier.isStatic(modifiers))
                continue; // skip fields if they are synthetic or static
            if (!FieldScopeMask.matches(scopeMask, field))
                continue; // if field should be ignored by defined mask of class creator skip it
            res.add(new FieldProperties(field, factory));

        }
        return res;
    }

}
