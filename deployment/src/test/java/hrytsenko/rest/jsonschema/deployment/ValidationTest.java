package hrytsenko.rest.jsonschema.deployment;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;

import hrytsenko.rest.jsonschema.ValidateRequest;
import hrytsenko.rest.jsonschema.ValidateResponse;
import io.quarkus.test.QuarkusExtensionTest;
import io.restassured.http.ContentType;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class ValidationTest {

  @RegisterExtension
  static final QuarkusExtensionTest TEST =
      new QuarkusExtensionTest().withApplicationRoot(jar -> jar.addClasses(Resource.class));

  @Test
  void validRequest() {
    given()
        .contentType(ContentType.JSON)
        .body(
            """
            {
              "foo": "bar"
            }
            """)
        .when()
        .put("/resource")
        .then()
        .statusCode(204);
  }

  @Test
  void invalidRequest() {
    given()
        .contentType(ContentType.JSON)
        .body(
            """
            {
              "foo": null
            }
            """)
        .when()
        .put("/resource")
        .then()
        .statusCode(400);
  }

  @Test
  void validResponse() {
    given().when().get("/resource/valid").then().statusCode(200).body("foo", equalTo("bar"));
  }

  @Test
  void invalidResponse() {
    given().when().get("/resource/invalid").then().statusCode(500).body(not(containsString("foo")));
  }

  @Test
  void errorResponse() {
    given().when().get("/resource/error").then().statusCode(409).body(containsString("Conflict"));
  }

  @Path("/resource")
  static class Resource {

    static final String SCHEMA =
        """
        type: object
        properties:
          foo:
            type: string
        required:
          - foo
        additionalProperties: false
        """;

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @ValidateRequest(schema = SCHEMA)
    public void update(Payload payload) {
      /* Do nothing. */
    }

    @GET
    @Path("/valid")
    @Produces(MediaType.APPLICATION_JSON)
    @ValidateResponse(schema = SCHEMA)
    public Payload getValid() {
      return new Payload("bar");
    }

    @GET
    @Path("/invalid")
    @Produces(MediaType.APPLICATION_JSON)
    @ValidateResponse(schema = SCHEMA)
    public Payload getInvalid() {
      return new Payload(null);
    }

    @GET
    @Path("/error")
    @Produces(MediaType.APPLICATION_JSON)
    @ValidateResponse(schema = SCHEMA)
    public Payload getError() {
      throw new WebApplicationException(
          Response.status(Status.CONFLICT).entity(Map.of("message", "Conflict")).build());
    }

    public record Payload(String foo) {}
  }
}
