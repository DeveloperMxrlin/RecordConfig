/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.error;

public class ChangeableResult<T> extends Result<T> {

    public ChangeableResult() {
        super((T) null);
    }

    public void setResult(T result) {
        this.result = result;
    }

}
