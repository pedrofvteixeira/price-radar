package net.priceradar.testcontainers;

import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.TestInstance;

@Slf4j
@TestInstance(TestInstance.Lifecycle.PER_CLASS) // required for TestPropertyProvider
public abstract class AllTestContainers implements PostgresTestContainer, KafkaTestContainer, SchemaRegistryTestContainer, RedisTestContainer {

  @NotNull
  @Override
  public Map<String, String> getProperties() {

    // will be set as env. properties
    final Map<String, String> properties = new HashMap<>();
    properties.putAll(PostgresTestContainer.super.getProperties());
    properties.putAll(KafkaTestContainer.super.getProperties());
    properties.putAll(RedisTestContainer.super.getProperties());

    // Schema registry container requires a valid kafka container host, ports and network
    SchemaRegistryTestContainer.super.connectToKafka(KafkaTestContainer.CONTAINER);
    properties.putAll(SchemaRegistryTestContainer.super.getProperties());

    return properties;
  }
}
