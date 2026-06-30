package api.empik.coupon.domain.model;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.assertj.core.api.Assertions.*;

class CouponTest {
    @Test
    void newCouponStartsWithZeroUses() {
        Coupon c = Coupon.newCoupon(CouponCode.of("WIOSNA"), 5, CountryCode.of("PL"), Instant.now());
        assertThat(c.currentUses()).isZero();
        assertThat(c.id()).isNull();
        assertThat(c.isExhausted()).isFalse();
    }

    @Test
    void exhaustedWhenUsesReachMax() {
        Coupon c = new Coupon(1L, CouponCode.of("a"), Instant.now(), 2, 2, CountryCode.of("PL"));
        assertThat(c.isExhausted()).isTrue();
    }

    @Test
    void validForMatchingCountryOnly() {
        Coupon c = new Coupon(1L, CouponCode.of("a"), Instant.now(), 2, 0, CountryCode.of("PL"));
        assertThat(c.isValidForCountry(CountryCode.of("pl"))).isTrue();
        assertThat(c.isValidForCountry(CountryCode.of("DE"))).isFalse();
    }

    @Test
    void rejectsMaxUsesBelowOne() {
        assertThatThrownBy(() -> Coupon.newCoupon(CouponCode.of("a"), 0, CountryCode.of("PL"), Instant.now()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsCurrentAboveMax() {
        assertThatThrownBy(() -> new Coupon(1L, CouponCode.of("a"), Instant.now(), 2, 3, CountryCode.of("PL")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
