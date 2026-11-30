package hrytsenko.rest.jsonschema.deployment;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;

import jakarta.enterprise.inject.spi.DeploymentException;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.hamcrest.Matcher;

final class DeploymentProblems {

  private DeploymentProblems() {}

  static Matcher<String> problem(String annotation, String target) {
    return allOf(startsWith(annotation), containsString(target));
  }

  @SafeVarargs
  static Consumer<Throwable> reported(Matcher<String>... problems) {
    return failure -> {
      var deployment =
          Stream.iterate(failure, Objects::nonNull, Throwable::getCause)
              .filter(DeploymentException.class::isInstance)
              .findFirst()
              .orElseThrow(() -> new AssertionError("Expected deployment problems", failure));
      var messages =
          deployment.getSuppressed().length == 0
              ? List.of(deployment.getMessage())
              : Stream.of(deployment.getSuppressed()).map(Throwable::getMessage).toList();
      assertThat(messages, containsInAnyOrder(problems));
    };
  }
}
