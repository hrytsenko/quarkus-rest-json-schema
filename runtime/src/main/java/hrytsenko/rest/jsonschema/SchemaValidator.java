package hrytsenko.rest.jsonschema;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import org.everit.json.schema.Schema;
import org.everit.json.schema.ValidationException;
import org.everit.json.schema.loader.SchemaLoader;
import org.json.JSONObject;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.dataformat.yaml.YAMLFactory;

@ApplicationScoped
public class SchemaValidator {

  public static final ObjectMapper YAML_READER = new ObjectMapper(new YAMLFactory());
  public static final ObjectMapper JSON_WRITER = new ObjectMapper();

  public void validate(String jsonContent, String yamlSchema) {
    try {
      loadSchema(yamlSchema).validate(new JSONObject(jsonContent));
    } catch (ValidationException exception) {
      throw new Exception("Validation failed", exception.getAllMessages());
    }
  }

  public static Schema loadSchema(String yamlSchema) {
    if (yamlSchema == null || yamlSchema.isBlank()) {
      throw new IllegalArgumentException("Schema must not be empty");
    }
    if (!(YAML_READER.readValue(yamlSchema, Object.class) instanceof Map<?, ?> schema)) {
      throw new IllegalArgumentException("Schema must be a YAML mapping");
    }
    return SchemaLoader.load(new JSONObject(JSON_WRITER.writeValueAsString(schema)));
  }

  public static class Exception extends RuntimeException {

    @Getter private final List<String> violations;

    public Exception(String message, List<String> violations) {
      super(message);
      this.violations = violations;
    }
  }
}
