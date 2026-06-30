package api.empik.coupon.support;

import api.empik.coupon.application.port.out.GeoIpProvider;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Base for integration tests that need a real PostgreSQL.
 *
 * <p>Uses the Testcontainers <em>singleton container</em> pattern: a single container is started
 * once in a static initializer and shared by every test class for the whole JVM run (Ryuk stops it
 * at shutdown). This keeps the JDBC URL/port stable across classes, so Spring's cached application
 * context stays valid between test classes — avoiding the per-class container restart that the
 * JUnit {@code @Testcontainers} lifecycle would otherwise cause.
 *
 * <p>GeoIP is replaced by a {@link MockitoBean} so integration tests never reach the network; each
 * subclass stubs {@link #geoIpProvider} as needed.
 */
@SpringBootTest
@ActiveProfiles("test")
public abstract class PostgresIntegrationTest {

    @MockitoBean
    protected GeoIpProvider geoIpProvider;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @BeforeEach
    void truncateTables() {
        jdbcTemplate.execute("TRUNCATE TABLE redemption, coupon RESTART IDENTITY CASCADE");
    }
}
