package mxrlin.config.parser;

import mxrlin.config.error.Error;
import mxrlin.config.error.Result;
import mxrlin.config.tree.ConfigNode;

import java.util.*;

public class ParseResult extends Result<ConfigNode> {

    public ParseResult(ConfigNode result) {
        super(result);
    }

    public ParseResult(Error error) {
        super(error);
    }
}
