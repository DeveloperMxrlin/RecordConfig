package mxrlin.config.parser;

import java.lang.annotation.Annotation;

public class KeyProperties extends ParsedKey {

    private Class<?> targetType;
    private Annotation[] validators;

    public KeyProperties(String[] key, Class<?> targetType, Annotation[] validators) {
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
