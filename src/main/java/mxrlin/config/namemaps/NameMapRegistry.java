package mxrlin.config.namemaps;

import java.util.ArrayList;
import java.util.List;

public class NameMapRegistry {

    private static final List<INameMap> nameMaps = new ArrayList<>();

    static {
        nameMaps.add(new CamelCase());
        nameMaps.add(new DotCase());
        nameMaps.add(new KebabCase());
        nameMaps.add(new PascalCase());
        nameMaps.add(new ScreamingSnakeCase());
        nameMaps.add(new SnakeCase());
        nameMaps.add(new TrainCase());
    }

    public static INameMap getNameMap(String nameMap){
        for (INameMap map : nameMaps) {
            if(map.name().equalsIgnoreCase(nameMap)) return map;
        }
        return null;
    }

}
