/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.error;

public class Error {

    private final int code;
    private final String message;
    private final Exception exception;
    private boolean handled = false;

    public Error(int code, String message) {
        this.code = code;
        this.message = message;
        this.exception = null;
    }

    public Error(int code, String message, Exception exception) {
        this.code = code;
        this.message = message;
        this.exception = exception;
    }

    public Error(int code, String message, Exception exception, boolean handled) {
        this.handled = handled;
        this.exception = exception;
        this.message = message;
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public Exception getException() {
        return exception;
    }

    public boolean hasException() {
        return exception != null;
    }

    public boolean isHandled() {
        return handled;
    }

    public void markHandled() {
        handled = true;
    }
}
