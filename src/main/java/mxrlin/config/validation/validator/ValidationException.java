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
import mxrlin.config.tree.ConfigNode;

public class ValidationException extends RuntimeException {

    private Result<ConfigNode> result;

    public ValidationException(Result<ConfigNode> result) {
        this.result = result;
        super(result.getErrors().size() + " Validation errors");
    }

    public Result<ConfigNode> getResult() {
        return result;
    }
}
