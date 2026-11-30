package hrytsenko.rest.jsonschema.deployment;

import hrytsenko.rest.jsonschema.SchemaValidator;
import hrytsenko.rest.jsonschema.ValidateRequest;
import hrytsenko.rest.jsonschema.ValidateResponse;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.arc.deployment.ValidationPhaseBuildItem.ValidationErrorBuildItem;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.AdditionalIndexedClassesBuildItem;
import io.quarkus.deployment.builditem.CombinedIndexBuildItem;
import io.quarkus.deployment.builditem.FeatureBuildItem;
import jakarta.enterprise.inject.spi.DeploymentException;
import java.lang.annotation.Annotation;
import java.util.Optional;
import java.util.stream.Stream;
import org.jboss.jandex.AnnotationInstance;
import org.jboss.jandex.AnnotationTarget;
import org.jboss.jandex.IndexView;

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

  @BuildStep
  ValidationErrorBuildItem annotationErrors(CombinedIndexBuildItem combinedIndex) {
    var index = combinedIndex.getIndex();
    return new ValidationErrorBuildItem(
        Stream.concat(
                checkAnnotations(index, ValidateRequest.class, ValidateRequest.Interceptor.class),
                checkAnnotations(index, ValidateResponse.class, ValidateResponse.Interceptor.class))
            .toList());
  }

  private static Stream<Throwable> checkAnnotations(
      IndexView index, Class<? extends Annotation> annotationType, Class<?> interceptorType) {
    return index.getAnnotations(annotationType).stream()
        .map(annotation -> checkAnnotation(annotation, annotationType, interceptorType))
        .flatMap(Optional::stream);
  }

  private static Optional<Throwable> checkAnnotation(
      AnnotationInstance annotation,
      Class<? extends Annotation> annotationType,
      Class<?> interceptorType) {
    var target = annotation.target();
    if (target.kind() == AnnotationTarget.Kind.CLASS) {
      if (target.asClass().name().toString().equals(interceptorType.getName())) {
        return Optional.empty();
      }
      return Optional.of(invalidTarget(annotationType, target));
    }

    var schema = annotation.value("schema");
    try {
      SchemaValidator.loadSchema(schema != null ? schema.asString() : null);
      return Optional.empty();
    } catch (RuntimeException exception) {
      return Optional.of(invalidSchema(annotationType, target, exception));
    }
  }

  private static DeploymentException invalidTarget(
      Class<? extends Annotation> annotationType, AnnotationTarget target) {
    return new DeploymentException(
        "@%s is supported on resource methods only, found on class %s"
            .formatted(annotationType.getSimpleName(), target.asClass().name()));
  }

  private static DeploymentException invalidSchema(
      Class<? extends Annotation> annotationType,
      AnnotationTarget target,
      RuntimeException exception) {
    var method = target.asMethod();
    var location =
        "@%s on %s#%s"
            .formatted(
                annotationType.getSimpleName(), method.declaringClass().name(), method.name());
    return new DeploymentException(
        location + " has invalid schema: " + exception.getMessage(), exception);
  }
}
