package mxrlin.config.reflection;

import mxrlin.config.RecordConfig;
import mxrlin.config.parser.ParsedKey;
import mxrlin.config.parser.ParsedObject;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Initiator {

    private final RecordConfig config;

    public Initiator(RecordConfig recordConfig){
        this.config = recordConfig;
    }

    private <T> T initiate(Class<T> clazz, List<FieldSpec> fieldSpecs, Map<ParsedKey, ParsedObject> parsedObjects){
        if(clazz.isRecord()) return instantiateRecord(clazz, fieldSpecs, parsedObjects);
        else return instantiateClass(clazz, fieldSpecs, parsedObjects);
    }

    private <T> T instantiateClass(Class<T> clazz, List<FieldSpec> fieldSpecs, Map<ParsedKey, ParsedObject> parsedObjects) {
        try {
            Constructor<T> constructor = clazz.getDeclaredConstructor();
            constructor.setAccessible(true);
            T instance = constructor.newInstance();

            for (FieldSpec spec : fieldSpecs) {
                ParsedKey key = new ParsedKey(config.fieldSpecToKey(spec));
                ParsedObject parsed = parsedObjects.get(key);
                if (parsed == null) {
                    continue;
                }

                Field field = clazz.getDeclaredField(spec.getName());
                field.setAccessible(true);

                Object convertedValue = parsed.as(spec.getType());
                field.set(instance, convertedValue);
            }

            return instance;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Couldn't create instance of " + clazz.getName(), e);
        }
    }

    private <T> T instantiateRecord(Class<T> clazz, List<FieldSpec> fieldSpecs, Map<ParsedKey, ParsedObject> parsedObjects){

        try {
            RecordComponent[] components = clazz.getRecordComponents();
            Class<?>[] paramTypes = new Class<?>[components.length];
            Object[] args = new Object[components.length];

            Map<String, FieldSpec> specByName = new HashMap<>();
            for (FieldSpec spec : fieldSpecs) {
                specByName.put(spec.getName(), spec);
            }

            for (int i = 0; i < components.length; i++) {
                RecordComponent component = components[i];
                paramTypes[i] = component.getType();

                FieldSpec spec = specByName.get(component.getName());

                if(spec == null){
                    args[i] = defaultValueFor(component.getType());
                }else{
                    ParsedKey key = new ParsedKey(config.fieldSpecToKey(spec));
                    ParsedObject parsed = parsedObjects.get(key);
                    args[i] = parsed.as(component.getType());
                }
            }

            Constructor<T> canonicalConstructor = clazz.getDeclaredConstructor(paramTypes);
            canonicalConstructor.setAccessible(true);
            return canonicalConstructor.newInstance(args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot instantiate record class " + clazz.getName(), e);
        }

    }

    private Object defaultValueFor(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == char.class) return '\0';
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0.0f;
        if (type == double.class) return 0.0d;
        return null;
    }

}
