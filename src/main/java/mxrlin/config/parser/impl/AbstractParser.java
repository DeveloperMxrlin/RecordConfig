package mxrlin.config.parser.impl;

import mxrlin.config.error.Error;
import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.ParseResult;
import mxrlin.config.parser.ParsedKey;
import mxrlin.config.parser.PreParsedKey;

import java.io.*;
import java.util.List;

public abstract class AbstractParser {

    public abstract ParseResult parseReader(BufferedReader reader, List<PreParsedKey> keys, NameMaps nameMap);

    public ParseResult parseAll(InputStream inputStream) {
        return parse(inputStream, null);
    }

    public ParseResult parse(InputStream stream, List<PreParsedKey> requiredKeys) {
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(stream))){
            return parseReader(reader, requiredKeys, null);
        } catch (IOException e) {
            return new ParseResult(new Error(100, "An error occured while reading InputStream", e));
        }
    }

    public ParseResult parse(File file){
        try {
            return parseAll(new FileInputStream(file));
        } catch (FileNotFoundException e) {
            return new ParseResult(new Error(101, "An error occured while creating FileInputStream", e));
        }
    }

}
