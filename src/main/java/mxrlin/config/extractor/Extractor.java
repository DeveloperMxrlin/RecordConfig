package mxrlin.config.extractor;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;

/**
 * Extracts needed values from a class or record
 */
public class Extractor {

    public List<FieldSpec> extractFieldSpecs(Class<?> clazz){
        if(clazz.isRecord()){
            return extractFieldSpecsFromRecord(clazz);
        }else{
            
        }
    }
    
    public List<FieldSpec> extractFieldSpecsFromRecord(Class<?> recordClazz){
        if(!recordClazz.isRecord()) return null;

        RecordComponent[] components = recordClazz.getRecordComponents();
        List<FieldSpec> res = new ArrayList<>();

        for (RecordComponent component : components) {
            try {
                Field f = recordClazz.getDeclaredField(component.getName());
                res.add(new FieldSpec(f));
            } catch (NoSuchFieldException ignored) {}
        }
        return res;
    }

    public List<FieldSpec> extractFieldSpecsFromClass(Class<?> clazz){

    }

}
