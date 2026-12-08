package mxrlin.config.parser;

import mxrlin.config.namemaps.NameMaps;

import java.util.Arrays;

public class ParsedKey {

    private final String[] key;

    public ParsedKey(String[] key){
        this.key = key;
    }

    public String transform(NameMaps nameMaps){
        return nameMaps.getInstance().toName(key);
    }

    public String[] getKey() {
        return key;
    }

    public boolean hasMoreInformation(){
        return this instanceof KeyProperties;
    }

    public KeyProperties asPreParsedKey(){
        return (KeyProperties) this;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ParsedKey other)) return false;

        return Arrays.equals(this.key, other.getKey());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(key);
    }

    @Override
    public String toString() {
        return NameMaps.DOTCASE.getInstance().toName(getKey());
    }
}
