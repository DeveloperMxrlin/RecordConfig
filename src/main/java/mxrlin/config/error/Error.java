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
    private final int line;
    private final int column;
    private boolean handled = false;

    public Error(int code, String message) {
        this(code, message, null, false, -1, -1);
    }

    public Error(int code, String message, Exception exception) {
        this(code, message, exception, false, -1, -1);
    }

    public Error(int code, String message, Exception exception, boolean handled) {
        this(code, message, exception, handled, -1, -1);
    }

    public Error(int code, String message, int line, int column) {
        this(code, message, null, false, line, column);
    }

    public Error(int code, String message, Exception exception, int line, int column) {
        this(code, message, exception, false, line, column);
    }

    public Error(int code, String message, Exception exception, boolean handled, int line, int column) {
        this.handled = handled;
        this.exception = exception;
        this.message = message;
        this.code = code;
        this.line = line;
        this.column = column;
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

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    public boolean hasPosition() {
        return line > 0 && column > 0;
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
