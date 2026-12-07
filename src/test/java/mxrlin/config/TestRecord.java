package mxrlin.config;

import mxrlin.config.validation.Default;
import mxrlin.config.validation.Range;
import mxrlin.config.validation.Required;

public record TestRecord(
        String text,
        @Range(max = 10) @Default("5") int number,
        @Required boolean active,
        String multiplePathsDeep) {
}
