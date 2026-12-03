package mxrlin.config.parser;

import java.text.DateFormat;
import java.text.ParseException;
import java.util.Date;

public class ParsedObject {

    private String key;
    private Object value;

    public ParsedObject(String key, Object value){
        this.key = key;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public Object get(){
        return value;
    }

    public String getString(){
        return String.valueOf(value);
    }

    public int getInt(){
        return Integer.parseInt(getString());
    }

    public double getDouble(){
        return Double.parseDouble(getString());
    }

    public float getFloat(){
        return Float.parseFloat(getString());
    }

    public Date getDate() throws ParseException {
        return DateFormat.getDateInstance().parse(getString());
    }

}
