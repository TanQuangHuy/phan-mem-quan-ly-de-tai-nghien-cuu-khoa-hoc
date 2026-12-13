package vn.edu.ute.nckh;

import jakarta.persistence.EntityManager;
import jakarta.persistence.metamodel.EntityType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class LocalDatabaseValidationTest {

    @BeforeAll
    static void checkLocalMySqlReachable() {
        boolean reachable;
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", 3306), 1500);
            reachable = true;
        } catch (Exception e) {
            reachable = false;
        }
        assumeTrue(reachable, "Local MySQL 127.0.0.1:3306 is not reachable");
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void localMySqlConnectionForeignKeysEntitiesAndEndpointsAreValid() throws Exception {
        String currentDb = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
        assertThat(currentDb).isEqualToIgnoringCase("DATN");

        Set<EntityType<?>> entities = entityManager.getMetamodel().getEntities();
        assertThat(entities).hasSize(27);

        Integer fkCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
                WHERE CONSTRAINT_SCHEMA = DATABASE() AND CONSTRAINT_TYPE = 'FOREIGN KEY'
                """,
                Integer.class
        );
        assertThat(fkCount).isNotNull().isGreaterThanOrEqualTo(20);

        Integer khoaCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM khoa", Integer.class);
        Integer vaiTroCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vai_tro", Integer.class);
        Integer bieuMauCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM bieu_mau_danh_muc", Integer.class);
        assertThat(khoaCount).isGreaterThan(0);
        assertThat(vaiTroCount).isGreaterThanOrEqualTo(10);
        assertThat(bieuMauCount).isGreaterThanOrEqualTo(26);

        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.version").value("v1"));
    }
}
