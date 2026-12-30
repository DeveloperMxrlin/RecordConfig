/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config;

import mxrlin.config.error.Error;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ConfigLoaderException extends RuntimeException {

    private final List<Error> errors;

    public ConfigLoaderException(Error error) {
        this(List.of(error));
    }

    public ConfigLoaderException(List<Error> errors) {
        super(messageFor(errors));
        this.errors = List.copyOf(errors);
    }

    private static String messageFor(List<Error> errors) {
        if (errors == null || errors.isEmpty()) {
            throw new IllegalArgumentException("At least one error is required");
        }
        if (errors.size() == 1) return errors.getFirst().getMessage();
        return "Configuration loading failed with " + errors.size() + " errors";
    }

    public Error getError() {
        return errors.get(0);
    }

    public List<Error> getErrors() {
        return errors;
    }

}
