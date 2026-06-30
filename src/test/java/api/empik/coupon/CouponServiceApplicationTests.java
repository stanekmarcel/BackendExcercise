package api.empik.coupon;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CouponServiceApplicationTests {
    @Test
    void mainClassIsAnnotated() {
        assertThat(CouponServiceApplication.class
                .isAnnotationPresent(org.springframework.boot.autoconfigure.SpringBootApplication.class))
                .isTrue();
    }
}
