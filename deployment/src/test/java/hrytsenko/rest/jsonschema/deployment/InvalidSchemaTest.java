package hrytsenko.rest.jsonschema.deployment;

import static hrytsenko.rest.jsonschema.deployment.DeploymentProblems.problem;
import static hrytsenko.rest.jsonschema.deployment.DeploymentProblems.reported;
import static org.junit.jupiter.api.Assertions.fail;

import hrytsenko.rest.jsonschema.ValidateRequest;
import hrytsenko.rest.jsonschema.ValidateResponse;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class InvalidSchemaTest {

  @RegisterExtension
  static final QuarkusExtensionTest TEST =
      new QuarkusExtensionTest()
          .withApplicationRoot(jar -> jar.addClasses(Resource.class))
          .assertException(
              reported(
                  problem("@ValidateRequest", "InvalidSchemaTest$Resource#update"),
                  problem("@ValidateResponse", "InvalidSchemaTest$Resource#get")));

  @Test
  void buildFails() {
    fail("Build should fail");
  }

  @Path("/resource")
  static class Resource {

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @ValidateRequest
    public void update(String request) {
      /* Do nothing. */
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @ValidateResponse
    public String get() {
      return "{}";
    }
  }
}
