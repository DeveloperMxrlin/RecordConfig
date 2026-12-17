/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config;

import mxrlin.config.error.ErrorHandler;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.impl.PropertiesParser;
import mxrlin.config.validation.Default;
import mxrlin.config.validation.NotBlank;
import mxrlin.config.validation.OneOf;
import mxrlin.config.validation.Range;
import mxrlin.config.validation.Required;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RecordConfigFactoryTest {

    /**
     * Verifies that the default factory is shared and registers the built-in parsers and validators.
     */
    @Test
    void defaultFactoryRegistersBuiltInParsersAndValidators() {
        RecordConfigFactory factory = RecordConfigFactory.getDefaultFactory();

        assertSame(factory, RecordConfigFactory.getDefaultFactory());
        assertEquals(Set.of("properties", "json", "yml", "yaml"),
                factory.getParseRegistry().getRegistry().keySet());
        assertEquals(Set.of(Default.class, NotBlank.class, OneOf.class, Range.class, Required.class),
                factory.getValidationRegistry().getRegistry().keySet());
        assertSame(factory, factory.newLoader().getFactory());
    }

    /**
     * Verifies that the builder can enable defaults and configure the field-name map and error handler.
     */
    @Test
    void builderCanUseDefaultsAndConfigureTheFactory() {
        RecordConfigFactory factory = RecordConfigFactory.builder()
                .useDefaults()
                .defaultFieldNameMap(NameMaps.SNAKECASE)
                .errorHandler(ErrorHandler.SILENT_ABORT)
                .build();

        assertNotSame(RecordConfigFactory.getDefaultFactory(), factory);
        assertSame(NameMaps.SNAKECASE, factory.getDefaultFieldNameMap());
        assertSame(ErrorHandler.SILENT_ABORT, factory.getErrorHandler());
        assertEquals(Set.of("properties", "json", "yml", "yaml"),
                factory.getParseRegistry().getRegistry().keySet());
        assertEquals(Set.of(Default.class, NotBlank.class, OneOf.class, Range.class, Required.class),
                factory.getValidationRegistry().getRegistry().keySet());
    }

    /**
     * Verifies that a custom parser can load a resource without implicitly registering default parsers.
     */
    @Test
    void builderRegistersCustomParserWithoutImplicitlyAddingDefaults() {
        PropertiesParser parser = new PropertiesParser();
        RecordConfigFactory factory = RecordConfigFactory.builder()
                .addParser("CONF", parser)
                .errorHandler(ErrorHandler.SILENT_ABORT)
                .build();

        assertSame(parser, factory.getParseRegistry().get("conf"));
        assertFalse(factory.getParseRegistry().exists("properties"));

        var result = factory.newLoader()
                .fromResource("/record-config/factory/custom.conf")
                .loadResult(CustomFileConfig.class);

        assertFalse(result.hadErrors(), result.getErrors().toString());
        assertNotNull(result.getResult());
        assertEquals("loaded by custom parser", result.getResult().label());
    }

    /**
     * Verifies that the builder rejects null values for its configuration options.
     */
    @Test
    void builderRejectsNullConfigurationOptions() {
        assertThrows(NullPointerException.class,
                () -> RecordConfigFactory.builder().defaultFieldNameMap(null));
        assertThrows(NullPointerException.class,
                () -> RecordConfigFactory.builder().errorHandler(null));
        assertThrows(NullPointerException.class,
                () -> RecordConfigFactory.builder().addParser(null, new PropertiesParser()));
        assertThrows(NullPointerException.class,
                () -> RecordConfigFactory.builder().addParser("custom", null));
    }

    private record CustomFileConfig(String label) {
    }
}