package mxrlin.config;

import mxrlin.config.validation.Range;

public record TestRecord(
        String text,
        @Range(max = 10) int number) {
}
