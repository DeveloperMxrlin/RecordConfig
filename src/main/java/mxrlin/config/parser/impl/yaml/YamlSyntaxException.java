/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.parser.impl.yaml;

public class YamlSyntaxException extends RuntimeException {
    private final int line;
    private final int column;

    public YamlSyntaxException(String message) {
        super(message);
        this.line = -1;
        this.column = -1;
    }

    public YamlSyntaxException(String message, int line, int column) {
        super(message + " at line " + line + ", column " + column);
        this.line = line;
        this.column = column;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }
}
