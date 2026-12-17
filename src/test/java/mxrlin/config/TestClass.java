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

public class TestClass {

    @NotBlank
    private String name;

    @Range(min = 0, max = 100)
    @Default("25")
    private int retries;

    @Required
    private boolean enabled;

    @OneOf({"LOW", "MEDIUM", "HIGH"})
    private String level;

    private String multiplePathsDeep;

    private String[] tags;

    public String getName() {
        return name;
    }

    public int getRetries() {
        return retries;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getLevel() {
        return level;
    }

    public String getMultiplePathsDeep() {
        return multiplePathsDeep;
    }

    public String[] getTags() {
        return tags;
    }

}
