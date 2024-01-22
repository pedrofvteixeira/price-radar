package net.priceradar.testcontainers;

import io.confluent.kafka.schemaregistry.client.rest.RestService;
import io.micronaut.test.support.TestPropertyProvider;
import lombok.NonNull;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@TestInstance(TestInstance.Lifecycle.PER_CLASS) // required for TestPropertyProvider
public interface SchemaRegistryTestContainer extends TestPropertyProvider {

    int PORT = 8081;
    String BASE_DIR = "src/main/resources/schemas/";

    List<Pair<Path, String>> SCHEMAS = List.of(
            Pair.of(Paths.get(BASE_DIR + "item-price-update-event-key.json"), "item-price-update-event-key"),
            Pair.of(Paths.get(BASE_DIR + "item-price-update-event-value.json"), "item-price-update-event-value"),
            Pair.of(Paths.get(BASE_DIR + "item-register-command-value.json"), "item-register-command-value"),
            Pair.of(Paths.get(BASE_DIR + "item-registered-event-value.json"), "item-registered-event-value")
    );

    @SuppressWarnings("rawtypes")
    GenericContainer schemaRegistry = new GenericContainer("confluentinc/cp-schema-registry:7.2.2")
            .withExposedPorts(PORT)
            .withEnv("SCHEMA_REGISTRY_HOST_NAME", "schema-registry")
            .withEnv("SCHEMA_REGISTRY_LISTENERS", "http://0.0.0.0:" + PORT)
            .waitingFor(Wait.forHttp("/subjects").forStatusCode(200));

    static void registerSchema(@NonNull final Pair<Path, @NonNull String> schemaSubjectPair) {
        final String schemaType = "JSON";
        try {
            RestService svc = new RestService(String.format("http://%s:%d", schemaRegistry.getHost(), schemaRegistry.getMappedPort(PORT)));
            String schemaString = new String(Files.readAllBytes(schemaSubjectPair.getLeft()));
            svc.registerSchema(schemaString, schemaType, List.of(), schemaSubjectPair.getRight());
        } catch (Throwable t) {
            throw new RuntimeException("Cannot load schema into schema registry", t);
        }
    }

    default void connectToKafka(@NonNull final KafkaContainer kafka) {
        schemaRegistry.withEnv("SCHEMA_REGISTRY_KAFKASTORE_BOOTSTRAP_SERVERS",
                String.format("PLAINTEXT://%s", kafka.getNetworkAliases().get(0) + ":9092"));
        schemaRegistry.withNetwork(kafka.getNetwork());

        if (!schemaRegistry.isRunning()) {
            schemaRegistry.start();
            SCHEMAS.forEach(SchemaRegistryTestContainer::registerSchema);
        }
    }

    @Override
    @NonNull
    default Map<String, String> getProperties() {
        return Map.of("kafka.schema.registry.url",
                String.format("http://%s:%d", schemaRegistry.getHost(), schemaRegistry.getMappedPort(PORT)));
    }
}
