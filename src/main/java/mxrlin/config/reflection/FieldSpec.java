package mxrlin.config.reflection;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FieldSpec {

    private final String name;
    private final Class<?> type;
    private final List<Annotation> annotations;

    public FieldSpec(String name, Class<?> type, List<Annotation> annotations) {
        this.name = name;
        this.type = type;
        this.annotations = annotations;
    }

    public FieldSpec(Field field){
        this.name = field.getName();
        this.type = field.getType();
        this.annotations = new ArrayList<>();
        this.annotations.addAll(Arrays.asList(field.getAnnotations()));
    }

    public String getName() {
        return name;
    }

    public Class<?> getType() {
        return type;
    }

    public List<Annotation> getAnnotations() {
        return annotations;
    }

}
