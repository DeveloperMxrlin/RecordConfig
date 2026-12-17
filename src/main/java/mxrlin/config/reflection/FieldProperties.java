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
import mxrlin.config.parser.ParsedKey;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class FieldProperties extends ParsedKey {

    private final Class<?> type;
    private final List<Annotation> annotations;

    public FieldProperties(String name, Class<?> type, List<Annotation> annotations, RecordConfigFactory factory) {
        super(factory.getDefaultFieldNameMap().getInstance().toList(name));
        this.type = type;
        this.annotations = annotations;
    }

    public FieldProperties(Field field, RecordConfigFactory factory) {
        this(field.getName(), field.getType(), new ArrayList<>(List.of(field.getAnnotations())), factory);
    }

    public Class<?> getType() {
        return type;
    }

    public List<Annotation> getAnnotations() {
        return annotations;
    }

}
