package mxrlin.config.reflection;

import mxrlin.config.RecordConfig;
import mxrlin.config.error.ChangeableResult;
import mxrlin.config.error.Error;
import mxrlin.config.error.Result;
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

    public <T> Result<T> initiate(Class<T> clazz, List<FieldSpec> fieldSpecs, Map<ParsedKey, ParsedObject> parsedObjects){
        if(clazz.isRecord()) return instantiateRecord(clazz, fieldSpecs, parsedObjects);
        else return instantiateClass(clazz, fieldSpecs, parsedObjects);
    }

    private <T> Result<T> instantiateClass(Class<T> clazz, List<FieldSpec> fieldSpecs, Map<ParsedKey, ParsedObject> parsedObjects) {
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

            return new Result<>(instance);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Couldn't create instance of " + clazz.getName(), e);
        }
    }

    private <T> Result<T> instantiateRecord(Class<T> clazz, List<FieldSpec> fieldSpecs, Map<ParsedKey, ParsedObject> parsedObjects){

        ChangeableResult<T> result = new ChangeableResult<>();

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
                    args[i] = ParsedObject.defaultValueFor(component.getType());
                }else{
                    ParsedKey key = new ParsedKey(config.fieldSpecToKey(spec));
                    ParsedObject parsed = parsedObjects.get(key);
                    if(parsed == null){
                        args[i] = ParsedObject.defaultValueFor(component.getType());
                    }else args[i] = parsed.as(component.getType());
                }
            }

            Constructor<T> canonicalConstructor = clazz.getDeclaredConstructor(paramTypes);
            canonicalConstructor.setAccessible(true);
            result.setResult(canonicalConstructor.newInstance(args));
        } catch (ReflectiveOperationException e) {
            result.addError(new Error(150, "Cannot instantiate record class " + clazz.getName(), e));
        }catch (NullPointerException e){
            result.addError(new Error(151, "NullPointerException while instantiating record class " + clazz.getName(), e));
        }

        return result;

    }



}
