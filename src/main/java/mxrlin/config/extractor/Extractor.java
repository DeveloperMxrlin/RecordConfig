package mxrlin.config.extractor;

import mxrlin.config.annotations.validator.FieldScopeMask;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Extracts needed values from a class or record
 */
public class Extractor {

    public List<FieldSpec> extractFieldSpecs(Class<?> clazz){
        if(clazz.isRecord()){
            return extractFieldSpecsFromRecord(clazz);
        }else{
            return extractFieldSpecsFromClass(clazz);
        }
    }
    
    public List<FieldSpec> extractFieldSpecsFromRecord(Class<?> recordClazz){
        if(!recordClazz.isRecord()) return List.of();
        int mask = FieldScopeMask.fromClass(recordClazz);
        RecordComponent[] components = recordClazz.getRecordComponents();
        List<FieldSpec> res = new ArrayList<>();

        for (RecordComponent component : components) {
            try {
                Field f = recordClazz.getDeclaredField(component.getName());
                if(!FieldScopeMask.matchesRecord(mask, f, component)) continue;
                res.add(new FieldSpec(f));
            } catch (NoSuchFieldException ignored) {}
        }
        return res;
    }

    public List<FieldSpec> extractFieldSpecsFromClass(Class<?> clazz){
        int scopeMask = FieldScopeMask.fromClass(clazz);
        Field[] fields = clazz.getDeclaredFields();
        List<FieldSpec> res = new ArrayList<>();
        for (Field field : fields) {
            int modifiers = field.getModifiers();
            if(field.isSynthetic() || Modifier.isStatic(modifiers)) continue; // skip fields if they are synthetic or static
            if(!FieldScopeMask.matches(scopeMask, field)) continue; // if field should be ignored by defined mask of class creator skip it
            res.add(new FieldSpec(field));

        }
        return res;
    }

}
