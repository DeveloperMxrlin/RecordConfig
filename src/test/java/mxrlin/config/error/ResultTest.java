/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config.error;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResultTest {

    @Test
    void canAddErrorAfterConstructionWithSingleError() {
        Error initialError = new Error(1, "initial");
        Error additionalError = new Error(2, "additional");
        Result<String> result = new Result<>(initialError);

        result.addError(additionalError);

        assertEquals(List.of(initialError, additionalError), result.getErrors());
        assertTrue(result.hadErrors());
    }

    @Test
    void returnedErrorsCannotBeAddedToOrRemovedFrom() {
        Error error = new Error(1, "failure");
        Error additionalError = new Error(2, "additional");
        Result<String> result = new Result<>(error);
        List<Error> errors = result.getErrors();

        assertThrows(UnsupportedOperationException.class, () -> errors.add(new Error(2, "additional")));
        assertThrows(UnsupportedOperationException.class, () -> errors.remove(error));

        result.addError(additionalError);

        assertEquals(List.of(error), errors);
        assertEquals(2, result.getErrors().size());
        assertEquals(List.of(error, additionalError), result.getErrors());
    }

    @Test
    void resultValueConstructorRetainsItsResultAndSupportsAddingErrors() {
        Result<String> result = new Result<>("value");

        assertFalse(result.hadErrors());
        assertEquals("value", result.getResult());

        result.addError(new Error(1, "failure"));

        assertTrue(result.hadErrors());
        assertEquals(1, result.getErrors().size());
    }
}