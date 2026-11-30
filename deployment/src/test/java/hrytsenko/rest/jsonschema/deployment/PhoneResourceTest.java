package hrytsenko.rest.jsonschema.deployment;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;

import hrytsenko.rest.jsonschema.ValidateRequest;
import hrytsenko.rest.jsonschema.ValidateResponse;
import io.quarkus.test.QuarkusExtensionTest;
import io.restassured.http.ContentType;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class PhoneResourceTest {

  @RegisterExtension
  static final QuarkusExtensionTest TEST =
      new QuarkusExtensionTest().withApplicationRoot(jar -> jar.addClasses(PhoneResource.class));

  @Test
  void validRequest() {
    given()
        .contentType(ContentType.JSON)
        .body(
            """
            {
              "phone": "380950000000"
            }
            """)
        .when()
        .put("/phones/alice")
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
              "phone": "+380950000000"
            }
            """)
        .when()
        .put("/phones/bob")
        .then()
        .statusCode(400);
  }

  @Test
  void validResponse() {
    given()
        .when()
        .get("/phones/alice")
        .then()
        .statusCode(200)
        .body("phone", equalTo("380950000000"));
  }

  @Test
  void invalidResponse() {
    given()
        .when()
        .get("/phones/bob")
        .then()
        .statusCode(500)
        .body(not(containsString("+380950000000")));
  }

  @Slf4j
  @Path("/phones/{username}")
  static class PhoneResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @ValidateResponse(
        schema =
            """
            type: object
            properties:
              phone:
                type: string
                pattern: '^\\d{12}$'
            required:
              - phone
            additionalProperties: false
            """)
    public GetPhoneResponse getPhone(@PathParam("username") String username) {
      log.info("Get phone for '{}'", username);
      return switch (username) {
        case "alice" -> new GetPhoneResponse("380950000000");
        case "bob" -> new GetPhoneResponse("+380950000000");
        default -> throw new BadRequestException("Unknown username");
      };
    }

    public record GetPhoneResponse(String phone) {}

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @ValidateRequest(
        schema =
            """
            type: object
            properties:
              phone:
                type: string
                pattern: '^\\d{12}$'
            required:
              - phone
            additionalProperties: false
            """)
    public void updatePhone(@PathParam("username") String username, UpdatePhoneRequest request) {
      log.info("Set phone for '{}' to '{}'", username, request);
    }

    public record UpdatePhoneRequest(String phone) {}
  }
}
