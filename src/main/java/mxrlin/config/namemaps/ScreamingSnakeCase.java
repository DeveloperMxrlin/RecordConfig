package mxrlin.config.namemaps;

public class ScreamingSnakeCase extends SnakeCase {
    @Override
    public String toName(String[] list) {
        String s = super.toName(list);
        return s.toUpperCase();
    }
    @Override
    public String name() {
        return "SCREAMING_SNAKE_CASE";
    }
}
