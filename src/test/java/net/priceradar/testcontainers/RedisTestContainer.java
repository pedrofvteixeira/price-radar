package net.priceradar.testcontainers;

import io.micronaut.test.support.TestPropertyProvider;
import java.util.Map;
import javax.annotation.Nonnull;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

@TestInstance(TestInstance.Lifecycle.PER_CLASS) // required for TestPropertyProvider
public interface RedisTestContainer extends TestPropertyProvider {

  int PORT = 6379;

  @SuppressWarnings("rawtypes")
  GenericContainer redis = new GenericContainer("redis:latest")
    .withExposedPorts(PORT)
    .withEnv("ALLOW_EMPTY_PASSWORD", "yes")
    .waitingFor(Wait.forLogMessage(".*Ready to accept connections.*\\n", 1));

  @Override
  @Nonnull
  default Map<String, String> getProperties() {
    if (!redis.isRunning()) {
      redis.start();
    }
    // overrides property declared in application.yaml
    return Map.of("redis.uri", String.format("redis://%s:%d", redis.getHost(), redis.getMappedPort(PORT)));
  }
}
