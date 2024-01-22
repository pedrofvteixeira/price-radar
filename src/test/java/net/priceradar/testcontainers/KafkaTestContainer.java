package net.priceradar.testcontainers;

import io.micronaut.test.support.TestPropertyProvider;
import java.util.Map;
import lombok.NonNull;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.utility.DockerImageName;

@TestInstance(TestInstance.Lifecycle.PER_CLASS) // required for TestPropertyProvider
public interface KafkaTestContainer extends TestPropertyProvider {

  Integer[] PORTS = new Integer[] {9092, 9093};

  KafkaContainer CONTAINER = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.2.2"))
    .withNetwork(Network.newNetwork())
    .withExposedPorts(PORTS);


  @NonNull
  @Override
  default Map<String, String> getProperties() {
    if (!CONTAINER.isRunning()) {
      CONTAINER.start();
    }
    return Map.of("kafka.bootstrap.servers", CONTAINER.getBootstrapServers()); // will be set as env. properties
  }
}
