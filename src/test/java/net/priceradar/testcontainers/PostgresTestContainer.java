package net.priceradar.testcontainers;

import io.micronaut.test.support.TestPropertyProvider;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.PostgreSQLContainer;

import java.util.Map;

import static java.lang.String.format;

@SuppressWarnings("all")
@TestInstance(TestInstance.Lifecycle.PER_CLASS) // required for TestPropertyProvider
public interface PostgresTestContainer extends TestPropertyProvider {

    static final int DB_PORT = 5432;
    static final String DB_USER = "user";
    static final String DB_PASS = "password";
    static final String DB_SCHEMA = "test";

    PostgreSQLContainer<?> pg = new PostgreSQLContainer<>("postgres:16.1-alpine")
            .withDatabaseName(DB_SCHEMA)
            .withUsername(DB_USER)
            .withPassword(DB_PASS)
            .withExposedPorts(DB_PORT);

    default void setUp() {
        if (!pg.isRunning()) {
            pg.start();

            // running flyway manually because it's problematic to run it automatically with r2dbc
            final var ds = Flyway.configure()
                    .dataSource(pg.getJdbcUrl(), DB_USER, DB_PASS)
                    .cleanDisabled(false)
                    .load();
            ds.clean();
            ds.migrate();
        }
    }

    @Override
    default Map<String, String> getProperties() {
        setUp();
        final var url = format("jdbc:postgresql://%s:%s/%s", pg.getHost(), pg.getFirstMappedPort(), DB_SCHEMA);
        // overrides property declared in application.yaml
        return Map.of(
                "datasources.pg.url", url,
                "datasources.pg.username", DB_USER,
                "datasources.pg.password", DB_PASS,
                "flyway.datasources.pg.schema", DB_SCHEMA,
                "flyway.datasources.pg.default-schema", DB_SCHEMA
        );
    }
}

