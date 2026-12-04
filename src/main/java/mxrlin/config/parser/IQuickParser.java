package mxrlin.config.parser;

import java.io.InputStream;
import java.util.List;

/**
 * Only includes keys that are required in result instead of all
 */
public interface IQuickParser {

    ParseResult parseQuick(InputStream stream, List<ParsedKey> requiredKeys);

}
