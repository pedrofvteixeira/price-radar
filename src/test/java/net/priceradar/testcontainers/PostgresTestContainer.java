package net.priceradar.testcontainers;

import io.micronaut.test.support.TestPropertyProvider;
import java.util.Map;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.PostgreSQLContainer;

@SuppressWarnings("all")
@TestInstance(TestInstance.Lifecycle.PER_CLASS) // required for TestPropertyProvider
public interface PostgresTestContainer extends TestPropertyProvider {

  static final int DB_PORT = 5432;
  static final String DB_USER = "user";
  static final String DB_PASS = "password";
  static final String DB_SCHEMA = "test";

  PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15.3-alpine")
    .withDatabaseName(DB_SCHEMA)
    .withUsername(DB_USER)
    .withPassword(DB_PASS)
    .withExposedPorts(DB_PORT);

  default void setUp() {
    if (!postgres.isRunning()) {
      postgres.start();

      // running flyway manually because it's problematic to run it automatically with r2dbc
      final var ds = Flyway.configure()
        .dataSource(postgres.getJdbcUrl(), DB_USER, DB_PASS)
        .cleanDisabled(false)
        .load();
      ds.clean();
      ds.migrate();
    }
  }

  @Override
  default Map<String, String> getProperties() {
    setUp();
    final var url = String.format("jdbc:postgresql://%s:%s/%s", postgres.getHost(), postgres.getFirstMappedPort(), DB_SCHEMA);
    // overrides property declared in application.yaml
    return Map.of(
      "datasources.pg-connection.url", url,
      "datasources.pg-connection.username", DB_USER,
      "datasources.pg-connection.password", DB_PASS,
      "flyway.datasources.pg-connection.schema", DB_SCHEMA,
      "flyway.datasources.pg-connection.default-schema", DB_SCHEMA
    );
  }
}

