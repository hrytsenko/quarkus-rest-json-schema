package hrytsenko.rest.jsonschema;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;

import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SchemaValidatorTest {

  SchemaValidator validator;

  @BeforeEach
  void init() {
    validator = new SchemaValidator();
  }

  @Test
  void validContent() {
    String content =
        """
        {
          "foo": "bar"
        }
        """;

    final var schema =
        """
        type: object
        properties:
          foo:
            type: string
        required:
          - foo
        """;

    validator.validate(content, schema);
  }

  @Test
  void invalidContent() {
    String content =
        """
        {
        }
        """;

    final var schema =
        """
        type: object
        properties:
          foo:
            type: string
        required:
          - foo
        """;

    assertThrows(SchemaValidator.Exception.class, () -> validator.validate(content, schema));
  }

  @ParameterizedTest
  @MethodSource
  void invalidSchema(String schema) {
    assertThrows(RuntimeException.class, () -> SchemaValidator.loadSchema(schema));
  }

  static Stream<Arguments> invalidSchema() {
    return Stream.of(
        argumentSet("No schema", (Object) null),
        argumentSet("Empty schema", ""),
        argumentSet("Blank schema", " "),
        argumentSet("Malformed YAML", "type: [object"),
        argumentSet("Invalid YAML mapping", "- type: object"),
        argumentSet("Invalid JSON schema", "type: invalid"));
  }
}
