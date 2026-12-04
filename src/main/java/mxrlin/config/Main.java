package mxrlin.config;

import mxrlin.config.namemaps.NameMaps;

public class Main {
    public static void main(String[] args){

        String[] testKey = {"test1", "keyof", "this"};

        for (NameMaps value : NameMaps.values()) {
            System.out.println(value.getDisplayName() + ": " + value.getInstance().toName(testKey));
        }

    }
}
