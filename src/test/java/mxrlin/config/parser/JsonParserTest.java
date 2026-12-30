/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.parser;

import mxrlin.config.error.Result;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.impl.json.JsonParser;
import mxrlin.config.tree.ArrayNode;
import mxrlin.config.tree.ObjectNode;
import mxrlin.config.tree.ValueNode;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class JsonParserTest {

    private final JsonParser parser = new JsonParser();

    /**
     * Verifies parsing nested JSON objects, arrays, escaped strings, and scalar values of different types.
     */
    @Test
    void parsesNestedObjectsArraysAndJsonScalarTypes() {
        Result<ObjectNode> result = parseResource("complex.json");

        assertFalse(result.hadErrors(), result.getErrors().toString());
        ObjectNode root = result.getResult();
        assertNotNull(root);
        assertEquals("Record \"Parser\"\n\u263a", value(root, "name").get());
        assertEquals(42, value(root, "count").get());
        assertEquals(2_147_483_648L, value(root, "large-count").get());
        assertEquals(Double.valueOf(-1250.0), value(root, "ratio").get());
        assertEquals(true, value(root, "enabled").get());
        assertNull(value(root, "missing").get());

        ObjectNode nested = root.get("nested").asObject();
        assertEquals("value", value(nested, "key").get());

        ArrayNode items = root.get("items").asArray();
        assertEquals(6, items.size());
        assertEquals(1, items.get(0).asValue().get());
        assertEquals("two", items.get(1).asValue().get());
        assertEquals(false, items.get(2).asValue().get());
        assertNull(items.get(3).asValue().get());
        assertEquals("item", value(items.get(4).asObject(), "type").get());
        assertEquals(3, items.get(5).asArray().get(0).asValue().get());
    }

    /**
     * Verifies that an empty JSON object produces an empty configuration object.
     */
    @Test
    void parsesEmptyObject() {
        Result<ObjectNode> result = parseResource("empty-object.json");

        assertFalse(result.hadErrors());
        assertNotNull(result.getResult());
        assertEquals(0, result.getResult().size());
    }

    /**
     * Verifies that malformed JSON syntax is reported as a parse error.
     */
    @Test
    void reportsMalformedJsonSyntax() {
        Result<ObjectNode> result = parseResource("malformed.json");

        assertTrue(result.hadErrors());
        assertEquals(304, result.getErrors().get(0).getCode());
        assertTrue(result.getErrors().get(0).getMessage().contains("Invalid JSON syntax"));
        assertTrue(result.getErrors().get(0).hasPosition());
        assertEquals(1, result.getErrors().get(0).getLine());
        assertTrue(result.getErrors().get(0).getColumn() > 0);
    }

    /**
     * Verifies that a JSON array is rejected when the configuration root must be an object.
     */
    @Test
    void rejectsNonObjectRoot() {
        Result<ObjectNode> result = parseResource("array-root.json");

        assertTrue(result.hadErrors());
        assertEquals(304, result.getErrors().get(0).getCode());
        assertTrue(result.getErrors().get(0).getMessage().contains("Root JSON element must be an object"));
    }

    @Test
    void parsesUtf8Strings() {
        Result<ObjectNode> result = parser.parse(new ByteArrayInputStream(
                "{\"message\":\"Grüße ☺\"}".getBytes(StandardCharsets.UTF_8)
        ));

        assertFalse(result.hadErrors(), result.getErrors().toString());
        assertEquals("Grüße ☺", value(result.getResult(), "message").get());
    }

    /**
     * Verifies that parsing a null reader returns a setup error.
     */
    @Test
    void reportsNullReader() {
        Result<ObjectNode> result = parser.parseReader(null, null, NameMaps.CAMELCASE);

        assertTrue(result.hadErrors());
        assertEquals(1, result.getErrors().get(0).getCode());
    }

    private Result<ObjectNode> parseResource(String name) {
        InputStream stream = getClass().getResourceAsStream("/parser/json/" + name);
        assertNotNull(stream, "Missing JSON test resource: " + name);
        return parser.parse(stream);
    }

    private ValueNode value(ObjectNode object, String key) {
        return object.get(key).asValue();
    }
}
