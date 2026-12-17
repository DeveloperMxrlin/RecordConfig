/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config;

import mxrlin.config.validation.*;

public record TestRecord(
        @NotBlank String text,
        @Range(min = 1, max = 10) @Default("5") int number,
        @Required boolean active,
        @OneOf(value = {"DEV", "STAGE", "PROD"}, ignoreCase = true) String environment,
        String multiplePathsDeep,
        int[] ports,
        SampleMode mode
) {
    public enum SampleMode {
        FAST, SAFE, STRICT
    }
}