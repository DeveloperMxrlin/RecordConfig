package mxrlin.config.parser.impl;

import mxrlin.config.namemaps.NameMaps;
import mxrlin.config.parser.IParser;
import mxrlin.config.parser.IQuickParser;
import mxrlin.config.parser.ParseResult;
import mxrlin.config.parser.ParsedKey;

import java.io.*;
import java.util.List;

public abstract class AbstractParser implements IParser, IQuickParser {

    public abstract ParseResult parseReader(BufferedReader reader, List<ParsedKey> keys, NameMaps nameMap);

    @Override
    public ParseResult parse(InputStream inputStream) {
        return parseQuick(inputStream, null);
    }

    @Override
    public ParseResult parseQuick(InputStream stream, List<ParsedKey> requiredKeys) {
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(stream))){
            return parseReader(reader, requiredKeys, null);
        } catch (IOException e) {
            return new ParseResult(100, "An error occured while reading InputStream", e);
        }
    }

    public ParseResult parse(File file){
        try {
            return parse(new FileInputStream(file));
        } catch (FileNotFoundException e) {
            return new ParseResult(100, "An error occured while creating FileInputStream", e);
        }
    }

}
