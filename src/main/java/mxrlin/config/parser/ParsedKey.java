package mxrlin.config.parser;

import mxrlin.config.namemaps.NameMaps;

import java.util.Arrays;

public class ParsedKey {

    private final String[] key;
    private Class<?> targetType;

    public ParsedKey(String[] key){
        this.key = key;
    }

    public ParsedKey(String[] key, Class<?> targetType){
        this.key = key;
        this.targetType = targetType;
    }

    public String transform(NameMaps nameMaps){
        return nameMaps.getInstance().toName(key);
    }

    public String[] getKey() {
        return key;
    }

    public Class<?> getTargetType() {
        return targetType;
    }

    public boolean hasTargetType(){
        return targetType != null;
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
}
