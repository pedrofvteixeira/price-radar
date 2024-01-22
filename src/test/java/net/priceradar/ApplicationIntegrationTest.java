package net.priceradar;

import static java.time.Duration.ofSeconds;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.containsString;

import io.micronaut.runtime.EmbeddedApplication;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import net.priceradar.testcontainers.AllTestContainers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ApplicationIntegrationTest extends AllTestContainers {

  static final int TIMEOUT_IN_SECS = 3;

  @Inject
  EmbeddedApplication<?> application;

  @Test
  void should_startApplication() {
    Assertions.assertTrue(application.isRunning());
  }

  @Test
  void should_returnHealthStatusUp(RequestSpecification spec) {
    await()
      .timeout(ofSeconds(TIMEOUT_IN_SECS))
      .untilAsserted(() ->
        spec
          .when()
          .get("/health")
          .then()
          .assertThat()
          .statusCode(200)
          .body(containsString("UP"))
      );
  }
}
