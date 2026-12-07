package mxrlin.config.parser;

import java.lang.annotation.Annotation;

public class PreParsedKey extends ParsedKey {

    private Class<?> targetType;
    private Annotation[] validators;

    public PreParsedKey(String[] key, Class<?> targetType, Annotation[] validators) {
        super(key);
        this.targetType = targetType;
        this.validators = validators;
    }

    public Class<?> getTargetType() {
        return targetType;
    }

    public Annotation[] getValidators() {
        return validators;
    }
}
