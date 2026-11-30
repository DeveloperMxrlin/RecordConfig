package mxrlin.config.parser;

import java.io.InputStream;
import java.util.Map;

public interface IParser {

    Map<String, Object> parse(InputStream inputStream);

}
