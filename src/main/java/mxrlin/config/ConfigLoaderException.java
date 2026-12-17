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

public class ConfigLoaderException extends RuntimeException {

    private Error error;

    public ConfigLoaderException(Error error) {
        this.error = error;
    }

    public Error getError() {
        return error;
    }

}
