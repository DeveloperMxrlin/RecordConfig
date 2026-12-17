/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.validation.validator;

import mxrlin.config.error.Result;
import mxrlin.config.parser.ParsedObject;
import mxrlin.config.reflection.FieldProperties;
import mxrlin.config.tree.ConfigNode;

import java.lang.annotation.Annotation;

public interface Validator<A extends Annotation> {

    default int priority() {
        return 0;
    }

    /**
     * Might change something or return null or the object it got
     */
    Result<ConfigNode> validate(ConfigNode node, FieldProperties fieldProperties, A annotation);

}
