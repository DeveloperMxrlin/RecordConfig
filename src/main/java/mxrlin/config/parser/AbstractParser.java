/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.parser;

import mxrlin.config.Source;
import mxrlin.config.error.ChangeableResult;
import mxrlin.config.error.Error;
import mxrlin.config.error.Result;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.reflection.FieldProperties;
import mxrlin.config.tree.ObjectNode;
import mxrlin.config.tree.ValueNode;

import java.io.*;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.List;

public abstract class AbstractParser {

    protected NameMaps getDefaultNameMap() {
        return NameMaps.DOTCASE;
    }

    public abstract Result<ObjectNode> parseReader(BufferedReader reader, List<FieldProperties> fieldProperties, NameMaps nameMap);

    public Result<ObjectNode> parse(InputStream stream) {
        return parse(stream, null);
    }

    public Result<ObjectNode> parse(InputStream stream, List<FieldProperties> fieldProperties) {
        if (stream == null) return Result.of(1, "InputStream cannot be null");
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                stream,
                StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
        ))) {
            return parseReader(reader, fieldProperties, null);
        } catch (IOException e) {
            return new Result<>(new Error(300, "An error occurred while reading UTF-8 InputStream", e));
        }
    }

    public Result<ObjectNode> parse(Source source, List<FieldProperties> fieldProperties) {
        ChangeableResult<ObjectNode> result = new ChangeableResult<>();
        if (source == null) return Result.of(1, "Source cannot be null");
        Result<InputStream> streamResult = source.getStream();
        if (streamResult.hadErrors()) return result.collectErrors("Source", streamResult);
        try {
            return parse(streamResult.getResult(), fieldProperties);
        } catch (Exception e) {
            return new Result<>(new Error(300, "An error occured while reading InputStream", e));
        }
    }

    protected String stripQuotes(String raw) {
        if (raw != null && raw.length() >= 2) {
            char first = raw.charAt(0);
            char last = raw.charAt(raw.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return raw.substring(1, raw.length() - 1);
            }
        }
        return raw;
    }

    protected void attachNode(ObjectNode root, String[] segments, ValueNode leaf) {
        if (segments == null || segments.length == 0) return;

        ObjectNode current = root;
        for (int i = 0; i < segments.length - 1; i++) {
            String part = segments[i];
            ObjectNode next;
            if (current.has(part) && current.get(part).isObject()) {
                next = current.get(part).asObject();
            } else {
                next = new ObjectNode(current, part);
                current.put(part, next);
            }
            current = next;
        }

        String leafName = segments[segments.length - 1];
        current.put(leafName, leaf);
    }

}
