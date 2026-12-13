package vn.edu.ute.nckh.common.web;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class HealthControllerTest {

    @Test
    void healthReturnsUpStatus() {
        HealthController controller = new HealthController();
        Map<String, Object> result = controller.health();
        assertThat(result).containsEntry("status", "UP");
        assertThat(result).containsKey("timestamp");
    }
}
