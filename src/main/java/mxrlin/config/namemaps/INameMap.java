package mxrlin.config.namemaps;

public interface INameMap {

    String name();

    String[] toList(String name);
    String toName(String[] list);

}
