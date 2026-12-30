/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.parser;

import mxrlin.config.RecordConfigFactory;
import mxrlin.config.error.Result;
import mxrlin.config.parser.impl.PropertiesParser;
import mxrlin.config.reflection.FieldProperties;
import mxrlin.config.tree.ObjectNode;
import mxrlin.config.tree.ValueNode;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PropertiesParserTest {

    private final PropertiesParser parser = new PropertiesParser();

    /**
     * Verifies parsing dotted keys, quoted values, whitespace, and comments.
     */
    @Test
    void parsesDottedKeysAndIgnoresComments() {
        Result<ObjectNode> result = parseResource("values.properties");

        assertFalse(result.hadErrors(), result.getErrors().toString());
        ObjectNode root = result.getResult();
        assertNotNull(root);
        assertEquals("localhost", value(root.get("server").asObject(), "host").get());
        assertEquals("8080", value(root.get("server").asObject(), "port").get());
        assertEquals("true", value(root.get("feature").asObject(), "enabled").get());
        assertEquals("left=right", value(root.get("quoted").asObject(), "value").get());
        assertEquals("single quoted", value(root.get("single").asObject(), "value").get());
        assertEquals("padded value", value(root, "message").get());
    }

    @Test
    void reportsMalformedLinesWithStructuredPositions() {
        Result<ObjectNode> result = parser.parse(new ByteArrayInputStream(
                "name=value\nthis line is invalid\n=missing-key\n".getBytes(StandardCharsets.UTF_8)
        ));

        assertTrue(result.hadErrors());
        assertEquals(2, result.getErrors().size());
        assertEquals(304, result.getErrors().get(0).getCode());
        assertEquals(2, result.getErrors().get(0).getLine());
        assertEquals(1, result.getErrors().get(0).getColumn());
        assertEquals(3, result.getErrors().get(1).getLine());
        assertEquals(1, result.getErrors().get(1).getColumn());
    }

    @Test
    void parsesUtf8Values() {
        Result<ObjectNode> result = parser.parse(new ByteArrayInputStream(
                "message=Grüße ☺".getBytes(StandardCharsets.UTF_8)
        ));

        assertFalse(result.hadErrors(), result.getErrors().toString());
        assertEquals("Grüße ☺", value(result.getResult(), "message").get());
    }

    /**
     * Verifies that property values are converted according to the supplied field types.
     */
    @Test
    void convertsValuesToFieldPropertyTypes() {
        List<FieldProperties> fieldProperties = List.of(
                fieldProperty("serverPort", int.class),
                fieldProperty("featureEnabled", boolean.class)
        );

        Result<ObjectNode> result = parseResource("values.properties", fieldProperties);

        assertFalse(result.hadErrors(), result.getErrors().toString());
        assertEquals(8080, value(result.getResult().get("server").asObject(), "port").get());
        assertEquals(true, value(result.getResult().get("feature").asObject(), "enabled").get());
    }

    /**
     * Verifies that a failed value conversion is reported while the original value remains available.
     */
    @Test
    void reportsConversionErrorsAndKeepsTheOriginalValue() {
        Result<ObjectNode> result = parseResource(
                "invalid-conversion.properties",
                List.of(fieldProperty("serverPort", int.class))
        );

        assertTrue(result.hadErrors());
        assertEquals(303, result.getErrors().get(0).getCode());
        assertEquals("not-a-number", value(result.getResult().get("server").asObject(), "port").get());
    }

    /**
     * Verifies that input containing only comments produces an empty object without errors.
     */
    @Test
    void returnsEmptyObjectForCommentOnlyInput() {
        Result<ObjectNode> result = parseResource("comments-only.properties");

        assertFalse(result.hadErrors());
        assertNotNull(result.getResult());
        assertEquals(0, result.getResult().size());
    }

    /**
     * Verifies that parsing a null reader returns a setup error.
     */
    @Test
    void reportsNullReader() {
        Result<ObjectNode> result = parser.parseReader(null, null, null);

        assertTrue(result.hadErrors());
        assertEquals(1, result.getErrors().get(0).getCode());
    }

    private Result<ObjectNode> parseResource(String name) {
        return parseResource(name, null);
    }

    private Result<ObjectNode> parseResource(String name, List<FieldProperties> fieldProperties) {
        InputStream stream = getClass().getResourceAsStream("/parser/properties/" + name);
        assertNotNull(stream, "Missing properties test resource: " + name);
        return parser.parse(stream, fieldProperties);
    }

    private FieldProperties fieldProperty(String name, Class<?> type) {
        return new FieldProperties(name, type, List.of(), RecordConfigFactory.getDefaultFactory());
    }

    private ValueNode value(ObjectNode object, String key) {
        return object.get(key).asValue();
    }
}
