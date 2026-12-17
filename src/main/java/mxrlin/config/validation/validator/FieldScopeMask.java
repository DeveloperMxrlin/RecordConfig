/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.validation.validator;

import mxrlin.config.validation.ConfigField;
import mxrlin.config.validation.FieldScope;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;

public final class FieldScopeMask {

    public static final int ONLY_TAGGED = 1;
    public static final int SCAN_PRIVATE = 1 << 1;
    public static final int SCAN_PUBLIC = 1 << 2;
    public static final int SCAN_PROTECTED = 1 << 3;
    public static final int SCAN_PKG_PRIVATE = 1 << 4;

    public static final int DEFAULT_MASK =
            SCAN_PRIVATE | SCAN_PUBLIC | SCAN_PROTECTED | SCAN_PKG_PRIVATE;

    private FieldScopeMask() {
    }

    public static int fromClass(Class<?> clazz) {
        FieldScope scope = clazz.getAnnotation(FieldScope.class);
        if (scope == null) {
            return DEFAULT_MASK;
        }

        int mask = 0;
        if (scope.onlyTagged()) mask |= ONLY_TAGGED;
        if (scope.scanPrivate()) mask |= SCAN_PRIVATE;
        if (scope.scanPublic()) mask |= SCAN_PUBLIC;
        if (scope.scanProtected()) mask |= SCAN_PROTECTED;
        if (scope.scanPackagePrivate()) mask |= SCAN_PKG_PRIVATE;
        return mask;
    }

    public static boolean hasFlag(int mask, int flag) {
        return (mask & flag) != 0;
    }

    public static boolean matches(int mask, Field field) {
        if (hasFlag(mask, ONLY_TAGGED) && !field.isAnnotationPresent(ConfigField.class)) {
            return false;
        }

        int mods = field.getModifiers();
        boolean isPublic = Modifier.isPublic(mods);
        boolean isProtected = Modifier.isProtected(mods);
        boolean isPrivate = Modifier.isPrivate(mods);
        boolean isPkgPrivate = !isPublic && !isProtected && !isPrivate;

        return (isPrivate && hasFlag(mask, SCAN_PRIVATE))
                || (isPublic && hasFlag(mask, SCAN_PUBLIC))
                || (isProtected && hasFlag(mask, SCAN_PROTECTED))
                || (isPkgPrivate && hasFlag(mask, SCAN_PKG_PRIVATE));
    }

    public static boolean matchesRecord(int mask, Field field, RecordComponent component) {
        if (hasFlag(mask, FieldScopeMask.ONLY_TAGGED)) {
            boolean tagged = field.isAnnotationPresent(ConfigField.class)
                    || component.isAnnotationPresent(ConfigField.class);
            if (!tagged) {
                return false;
            }
        }

        int mods = field.getModifiers();
        boolean isPublic = Modifier.isPublic(mods);
        boolean isProtected = Modifier.isProtected(mods);
        boolean isPrivate = Modifier.isPrivate(mods);
        boolean isPkgPrivate = !isPublic && !isProtected && !isPrivate;

        return (isPrivate && hasFlag(mask, FieldScopeMask.SCAN_PRIVATE))
                || (isPublic && hasFlag(mask, FieldScopeMask.SCAN_PUBLIC))
                || (isProtected && hasFlag(mask, FieldScopeMask.SCAN_PROTECTED))
                || (isPkgPrivate && hasFlag(mask, FieldScopeMask.SCAN_PKG_PRIVATE));
    }
}
