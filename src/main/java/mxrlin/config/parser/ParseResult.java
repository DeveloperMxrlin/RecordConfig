/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.parser;

import mxrlin.config.error.Error;
import mxrlin.config.error.Result;
import mxrlin.config.tree.ConfigNode;

import java.util.*;

public class ParseResult extends Result<ConfigNode> {

    public ParseResult(ConfigNode result) {
        super(result);
    }

    public ParseResult(Error error) {
        super(error);
    }
}
