package api.empik.coupon.domain.model;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class CouponCodeTest {
    @Test
    void normalizesCaseAndWhitespace() {
        assertThat(CouponCode.of("  WIOSNA ").value()).isEqualTo("wiosna");
    }

    @Test
    void equalIgnoringCase() {
        assertThat(CouponCode.of("WIOSNA")).isEqualTo(CouponCode.of("wiosna"));
        assertThat(CouponCode.of("WIOSNA").hashCode()).isEqualTo(CouponCode.of("wiosna").hashCode());
    }

    @Test
    void rejectsBlank() {
        assertThatThrownBy(() -> CouponCode.of("   ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CouponCode.of(null)).isInstanceOf(IllegalArgumentException.class);
    }
}
