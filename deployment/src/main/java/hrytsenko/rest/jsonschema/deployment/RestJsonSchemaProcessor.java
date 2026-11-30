package hrytsenko.rest.jsonschema.deployment;

import hrytsenko.rest.jsonschema.SchemaValidator;
import hrytsenko.rest.jsonschema.ValidateRequest;
import hrytsenko.rest.jsonschema.ValidateResponse;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.AdditionalIndexedClassesBuildItem;
import io.quarkus.deployment.builditem.FeatureBuildItem;

class RestJsonSchemaProcessor {

  private static final String FEATURE = "rest-json-schema";

  @BuildStep
  FeatureBuildItem feature() {
    return new FeatureBuildItem(FEATURE);
  }

  @BuildStep
  AdditionalBeanBuildItem validator() {
    return AdditionalBeanBuildItem.unremovableOf(SchemaValidator.class);
  }

  @BuildStep
  AdditionalIndexedClassesBuildItem interceptors() {
    return new AdditionalIndexedClassesBuildItem(
        ValidateRequest.class.getName(),
        ValidateRequest.Interceptor.class.getName(),
        ValidateResponse.class.getName(),
        ValidateResponse.Interceptor.class.getName());
  }

}
