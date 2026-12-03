package mxrlin.config.parser.impl;

import mxrlin.config.parser.IParser;
import mxrlin.config.parser.IQuickParser;
import mxrlin.config.parser.ParseResult;

import java.io.InputStream;
import java.util.List;

/**
 * For .properties or .env
 */
public class DefaultParser implements IParser, IQuickParser {
    @Override
    public ParseResult parse(InputStream inputStream) {
        return null;
    }

    @Override
    public ParseResult parseQuick(InputStream stream, List<String> requiredKeys) {
        return null;
    }
}
