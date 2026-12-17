/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.error;

import mxrlin.config.ConfigLoaderException;

import java.util.List;

public interface ErrorHandler {

    /*
    false to continue
    true to abort
     */
    boolean handleError(Error error);

    ErrorHandler LOG_AND_ABORT = error -> {
        System.err.println("Error {" + error.getCode() + "}: " + error.getMessage() +
                (error.hasException() ? ", with exception message '" + error.getException().getMessage() + "'" : ""));
        return true;
    };

    ErrorHandler LOG_AND_CONTINUE = error -> {
        System.err.println("Error {" + error.getCode() + "}: " + error.getMessage() +
                (error.hasException() ? ", with exception message '" + error.getException().getMessage() + "'" : ""));
        return false;
    };

    ErrorHandler SILENT_ABORT = _ -> true;

    ErrorHandler THROW = error -> {
        throw new ConfigLoaderException(error);
    };

}
