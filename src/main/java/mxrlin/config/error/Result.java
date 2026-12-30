/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.error;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Result<T> {

    public static <T> Result<T> of(int code, String message) {
        return new Result<>(new Error(code, message));
    }

    protected T result;
    protected final List<Error> errors;

    public Result(T result) {
        this.result = result;
        this.errors = new ArrayList<>();
    }

    public Result(Error error) {
        this.result = null;
        this.errors = new ArrayList<>();
        this.errors.add(error);
    }

    public T getResult() {
        return result;
    }

    public Result<T> addError(Error error) {
        this.errors.add(error);
        return this;
    }

    public List<Error> getErrors() {
        return List.copyOf(errors);
    }

    public boolean hasResult() {
        return result != null;
    }

    public boolean hadErrors() {
        return !errors.isEmpty();
    }

    public Result<T> collectErrors(String prefix, Result<?> result) {
        for (Error error : result.getErrors()) {
            this.errors.add(new Error(
                    error.getCode(),
                    prefix + ": " + error.getMessage(),
                    error.getException(),
                    error.isHandled(),
                    error.getLine(),
                    error.getColumn()
            ));
        }
        return this;
    }

}
