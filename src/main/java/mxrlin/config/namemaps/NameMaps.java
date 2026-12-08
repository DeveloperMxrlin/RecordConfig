package mxrlin.config.namemaps;

public enum NameMaps {

    CAMELCASE("camelCase", new CamelCase()),
    PASCALCASE("PascalCase", new PascalCase()),
    SNAKECASE("snake_case", new SnakeCase()),
    SCREAMINGSNAKECASE("SCREAMING_SNAKE_CASE", new ScreamingSnakeCase()),
    KEBABCASE("kebab-case", new KebabCase()),
    TRAINCASE("Train-Case", new TrainCase()),
    DOTCASE("dot.case", new DotCase());

    private String displayName;
    private INameMap instance;
    NameMaps(String displayName, INameMap instance){
        this.displayName = displayName;
        this.instance = instance;
    }

    public String getDisplayName() {
        return displayName;
    }

    public INameMap getInstance() {
        return instance;
    }

}
