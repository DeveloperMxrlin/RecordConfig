# RecordConfig

RecordConfig is a lightweight Java library for loading configuration files into Java records and regular classes. It parses configuration data into typed objects and provides field-name mapping, source merging, and annotation-based validation.

## Features

- Load `.properties`, `.json`, `.yml`, and `.yaml` files using the built-in parsers.
- Map values to Java records and regular classes, including nested fields and arrays.
- Merge multiple configuration sources; sources with higher priorities override values from lower-priority sources.
- Apply defaults and validate fields with annotations.
- Choose from common field-name conventions or register custom parsers and validators.
- Use `Result<T>` to inspect loading errors instead of receiving only the loaded object.

## Requirements

- Java 25 or later
- Maven (to build and run the test suite)

## Installation

The project is configured for JitPack builds. Add the JitPack repository and dependency to your Maven `pom.xml`:

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.github.DeveloperMxrlin</groupId>
        <artifactId>RecordConfig</artifactId>
        <version>1.0.0</version>
    </dependency>
</dependencies>
```

The requested version must be available as a Git tag or commit on the GitHub repository. The Maven project version is currently `1.0.0`.

## Quick start

Define a record and annotate its configuration fields as needed:

```java
import mxrlin.config.validation.Default;
import mxrlin.config.validation.Range;
import mxrlin.config.validation.Required;

public record ServerConfig(
        @Required String host,
        @Range(min = 1, max = 65535) @Default("8080") int port
) {}
```

Place `application.properties` on the classpath, for example under `src/main/resources`:

```properties
host=localhost
# port is optional and defaults to 8080
```

Load the resource into the record:

```java
import mxrlin.config.RecordConfigFactory;

ServerConfig config = RecordConfigFactory.getDefaultFactory()
        .newLoader()
        .fromResource("/application.properties")
        .load(ServerConfig.class);

System.out.println(config.host());
System.out.println(config.port());
```

`load(Class<T>)` returns the loaded object or throws `ConfigLoaderException` if any loading error was reported or no
object could be created. This is true even when the configured error handler continues. Use `loadResult(Class<T>)` when
you need to inspect errors or deliberately handle a partially loaded object:

```java
var result = RecordConfigFactory.getDefaultFactory()
        .newLoader()
        .fromResource("/application.properties")
        .loadResult(ServerConfig.class);

if (result.hadErrors()) {
    result.getErrors().forEach(error -> System.err.println(error.getMessage()));
}

// hasResult() means an object was created; it does not mean that loading was error-free.
ServerConfig config = result.getResult();
```

An error handler returning `false` continues loading, so `loadResult()` may contain both errors and a value. Returning
`true` aborts processing and may leave the result without a value. `ErrorHandler.THROW` throws immediately. In all cases,
`load()` does not return a value when the load reports errors.

## Supported formats and sources

The default factory registers parsers for:

| Format | File extensions |
| --- | --- |
| Java properties | `.properties` |
| JSON | `.json` |
| YAML | `.yml`, `.yaml` |

Sources can be added from classpath resources, files, paths, or URLs. For example, use `fromResource(...)` for a resource or `fromFile(...)` for a file. Multiple sources can be combined; a source with a higher explicit priority takes precedence over one with a lower priority. When priorities are omitted, sources added later receive higher default priorities.

## Field mapping and validation

Field names use camel case by default. Available mappings are camel case, Pascal case, snake case, screaming snake case, kebab case, train case, and dot case. Dot-separated keys can represent nested fields.

The default factory includes these validation annotations:

| Annotation | Purpose |
| --- | --- |
| `@Required` | Require a value to be present. |
| `@Default("...")` | Supply a default value when the configuration value is absent. |
| `@Range(min = ..., max = ...)` | Restrict a numeric value to an inclusive range. |
| `@OneOf({"...", "..."})` | Restrict a value to one of the listed strings; supports `ignoreCase = true`. |
| `@NotBlank` | Reject blank string values. |

These annotations can be used on record components and fields.

## Customization

Create a factory with the built-in parsers and validators, then choose a different default field-name mapping:

```java
import mxrlin.config.RecordConfigFactory;
import mxrlin.config.namemaps.NameMaps;

RecordConfigFactory factory = RecordConfigFactory.builder()
        .useDefaults()
        .defaultFieldNameMap(NameMaps.SNAKECASE)
        .build();
```

The factory builder also provides `addParser(...)` and `addValidator(...)` for registering custom implementations. A factory can create loaders with `newLoader()`.

## Build and test

Run the test suite with Maven and Java 25:

```bash
mvn test
```

