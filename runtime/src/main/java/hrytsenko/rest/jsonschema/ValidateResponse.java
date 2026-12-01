package hrytsenko.rest.jsonschema;

import jakarta.enterprise.util.Nonbinding;
import jakarta.ws.rs.ConstrainedTo;
import jakarta.ws.rs.NameBinding;
import jakarta.ws.rs.RuntimeType;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.ext.WriterInterceptor;
import jakarta.ws.rs.ext.WriterInterceptorContext;
import java.io.ByteArrayOutputStream;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.nio.charset.StandardCharsets;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@NameBinding
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidateResponse {

  @Nonbinding
  String schema() default "";

  @Slf4j
  @Provider
  @ValidateResponse
  @ConstrainedTo(RuntimeType.SERVER)
  @AllArgsConstructor
  @FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
  class Interceptor implements ContainerResponseFilter, WriterInterceptor {

    private static final String SUCCESSFUL = Interceptor.class.getName() + ".successful";

    ResourceInfo resource;
    SchemaValidator validator;

    /**
     * Records whether the response is successful, because a writer interceptor cannot see the
     * status. This lets the interceptor skip unsuccessful responses, which are not subject to
     * schema validation.
     */
    @Override
    public void filter(ContainerRequestContext request, ContainerResponseContext response) {
      request.setProperty(
          SUCCESSFUL, response.getStatusInfo().getFamily() == Response.Status.Family.SUCCESSFUL);
    }

    @SneakyThrows
    @Override
    public void aroundWriteTo(WriterInterceptorContext context) {
      if (Boolean.FALSE.equals(context.getProperty(SUCCESSFUL))) {
        log.debug(
            "Skip validation of unsuccessful response for '{}:{}'",
            resource.getResourceClass().getSimpleName(),
            resource.getResourceMethod().getName());
        context.proceed();
        return;
      }

      log.debug(
          "Validate response for '{}:{}'",
          resource.getResourceClass().getSimpleName(),
          resource.getResourceMethod().getName());

      var originalStream = context.getOutputStream();
      var interceptorStream = new ByteArrayOutputStream();
      context.setOutputStream(interceptorStream);

      context.proceed();

      var response = interceptorStream.toString(StandardCharsets.UTF_8);
      var schema = resource.getResourceMethod().getAnnotation(ValidateResponse.class).schema();
      try {
        validator.validate(response, schema);
      } catch (SchemaValidator.Exception exception) {
        log.error("Invalid response: {}", exception.getViolations());
        throw new WebApplicationException(
            Response.status(Response.Status.INTERNAL_SERVER_ERROR).build());
      }

      originalStream.write(interceptorStream.toByteArray());
      originalStream.flush();
    }
  }
}
