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
import mxrlin.config.parser.impl.yaml.YamlParser;
import mxrlin.config.tree.ArrayNode;
import mxrlin.config.tree.ObjectNode;
import mxrlin.config.tree.ValueNode;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class YamlParserTest {

    private final YamlParser parser = new YamlParser();

    /**
     * Verifies parsing YAML mappings, sequences, nested objects, and scalar values.
     */
    @Test
    void parsesMappingsSequencesAndScalarTypesFromResource() throws IOException {
        Result<ObjectNode> result = parseResource("complex.yaml");

        assertFalse(result.hadErrors(), result.getErrors().toString());
        ObjectNode root = result.getResult();
        assertNotNull(root);
        assertEquals("Test # application", value(root, "app-name").get());
        assertEquals(true, value(root, "enabled").get());
        assertEquals(3, value(root, "retries").get());
        assertEquals(1.5, value(root, "ratio").get());
        assertNull(value(root, "empty").get());

        ObjectNode nested = root.get("nested").asObject();
        assertEquals("Jane O'Reilly", value(nested, "user-name").get());

        ArrayNode items = root.get("items").asArray();
        assertEquals(3, items.size());
        assertEquals("alpha", items.get(0).asValue().get());
        assertEquals("beta # literal", items.get(1).asValue().get());
        assertEquals(7, items.get(2).asValue().get());

        ArrayNode servers = root.get("servers").asArray();
        ObjectNode firstServer = servers.get(0).asObject();
        assertEquals("localhost", value(firstServer, "host").get());
        assertEquals(8080, value(firstServer, "port").get());
    }

    /**
     * Verifies that leading tabs are accepted as indentation for nested YAML mappings.
     */
    @Test
    void parsesLeadingTabsAsIndentation() throws IOException {
        Result<ObjectNode> result = parseResource("tab-indentation.yaml");

        assertFalse(result.hadErrors(), result.getErrors().toString());
        assertEquals("nested", value(result.getResult().get("parent").asObject(), "child").get());
    }

    /**
     * Verifies that an empty or comment-only YAML document produces an empty object.
     */
    @Test
    void returnsEmptyObjectForEmptyOrCommentOnlyDocument() throws IOException {
        Result<ObjectNode> result = parseResource("empty.yaml");

        assertFalse(result.hadErrors());
        assertNotNull(result.getResult());
        assertEquals(0, result.getResult().size());
    }

    /**
     * Verifies that invalid YAML indentation is reported as a parse error.
     */
    @Test
    void reportsInvalidIndentation() throws IOException {
        Result<ObjectNode> result = parseResource("invalid-indentation.yaml");

        assertTrue(result.hadErrors());
        assertEquals(304, result.getErrors().get(0).getCode());
        assertTrue(result.getErrors().get(0).hasPosition());
    }

    /**
     * Verifies that a YAML sequence is rejected when the configuration root must be a mapping.
     */
    @Test
    void rejectsSequenceAsRoot() throws IOException {
        Result<ObjectNode> result = parseResource("sequence-root.yaml");

        assertTrue(result.hadErrors());
        assertEquals(39, result.getErrors().get(0).getCode());
    }

    @Test
    void rejectsUnconsumedSequenceAfterMappingWithPosition() {
        Result<ObjectNode> result = parser.parse(new ByteArrayInputStream(
                "name: value\n- item\n".getBytes(StandardCharsets.UTF_8)
        ));

        assertTrue(result.hadErrors());
        assertEquals(304, result.getErrors().get(0).getCode());
        assertEquals(2, result.getErrors().get(0).getLine());
        assertEquals(1, result.getErrors().get(0).getColumn());
    }

    @Test
    void rejectsUnterminatedQuotedScalarWithPosition() {
        Result<ObjectNode> result = parser.parse(new ByteArrayInputStream(
                "name: \"unterminated".getBytes(StandardCharsets.UTF_8)
        ));

        assertTrue(result.hadErrors());
        assertEquals(304, result.getErrors().get(0).getCode());
        assertEquals(1, result.getErrors().get(0).getLine());
        assertTrue(result.getErrors().get(0).getColumn() > 1);
    }

    @Test
    void parsesUtf8Strings() {
        Result<ObjectNode> result = parser.parse(new ByteArrayInputStream(
                "message: Grüße ☺".getBytes(StandardCharsets.UTF_8)
        ));

        assertFalse(result.hadErrors(), result.getErrors().toString());
        assertEquals("Grüße ☺", value(result.getResult(), "message").get());
    }

    /**
     * Verifies that parsing a null reader returns a setup error.
     */
    @Test
    void reportsNullReader() {
        Result<ObjectNode> result = parser.parseReader(null, null, NameMaps.KEBABCASE);

        assertTrue(result.hadErrors());
        assertEquals(1, result.getErrors().get(0).getCode());
    }

    private Result<ObjectNode> parseResource(String name) throws IOException {
        InputStream stream = getClass().getResourceAsStream("/parser/yaml/" + name);
        assertNotNull(stream, "Missing YAML test resource: " + name);
        return parser.parse(stream);
    }

    private ValueNode value(ObjectNode object, String key) {
        return object.get(key).asValue();
    }
}
