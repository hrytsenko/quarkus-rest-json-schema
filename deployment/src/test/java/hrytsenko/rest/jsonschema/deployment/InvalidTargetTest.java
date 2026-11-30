package hrytsenko.rest.jsonschema.deployment;

import static hrytsenko.rest.jsonschema.deployment.DeploymentProblems.problem;
import static hrytsenko.rest.jsonschema.deployment.DeploymentProblems.reported;
import static org.junit.jupiter.api.Assertions.fail;

import hrytsenko.rest.jsonschema.ValidateRequest;
import hrytsenko.rest.jsonschema.ValidateResponse;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class InvalidTargetTest {

  @RegisterExtension
  static final QuarkusExtensionTest TEST =
      new QuarkusExtensionTest()
          .withApplicationRoot(jar -> jar.addClasses(Resource.class))
          .assertException(
              reported(
                  problem("@ValidateRequest", "InvalidTargetTest$Resource"),
                  problem("@ValidateResponse", "InvalidTargetTest$Resource")));

  @Test
  void buildFails() {
    fail("Build should fail");
  }

  @Path("/resource")
  @ValidateRequest(schema = "type: object")
  @ValidateResponse(schema = "type: object")
  static class Resource {

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String update(String request) {
      return request;
    }
  }
}
