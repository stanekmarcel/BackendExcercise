package api.empik.coupon.domain.model;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class UserIdTest {
    @Test
    void keepsTrimmedValue() {
        assertThat(UserId.of(" user-123 ").value()).isEqualTo("user-123");
    }

    @Test
    void rejectsBlank() {
        assertThatThrownBy(() -> UserId.of(" ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> UserId.of(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void equalByValue() {
        assertThat(UserId.of("u1")).isEqualTo(UserId.of("u1"));
    }
}
