package mxrlin.config.namemaps;

public class SnakeCase extends GenericCase {
    public SnakeCase() {
        super('_');
    }
    @Override
    public String name() {
        return "snake_case";
    }
}
