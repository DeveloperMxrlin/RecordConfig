package mxrlin.config.namemaps;

public class KebabCase extends GenericCase{
    public KebabCase() {
        super('-');
    }
    @Override
    public String name() {
        return "kebab-case";
    }
}
