package no.catenda.authz;

import org.testcontainers.postgresql.PostgreSQLContainer;
import lombok.experimental.UtilityClass;

/**
 * Utility class to aggregate docker containers for testcontainers so they are not duplicated across the tests.
 * IMPORTANT - containers are required to be started on JVM class load, as different tests (ex.
 * infrastructure ones will run just one of them vs system test will run all of them) will require different
 * set.
 * <pre><code>
 *       static {
 *         POSTGRES.start();
 *     }
 * </code></pre>
 */
@UtilityClass
public final class SharedContainers {

    public static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:16-alpine")
                    .withExposedPorts(5432)
                    .withDatabaseName("postgres")
                    .withUsername("postgres")
                    .withPassword("postgres");
}
