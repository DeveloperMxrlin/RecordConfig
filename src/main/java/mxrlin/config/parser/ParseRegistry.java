/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.parser;

import mxrlin.config.parser.impl.yaml.YamlParser;
import mxrlin.config.parser.impl.json.JsonParser;
import mxrlin.config.parser.impl.PropertiesParser;

import java.util.HashMap;
import java.util.Map;

public class ParseRegistry {

    private final Map<String, AbstractParser> parserRegistry = new HashMap<>();

    {
        this.parserRegistry.put("properties", new PropertiesParser());
        this.parserRegistry.put("json", new JsonParser());
        this.parserRegistry.put("yml", new YamlParser());
    }

    public AbstractParser getParser(String fileExt) {
        return this.parserRegistry.get(fileExt);
    }

}
