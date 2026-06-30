package api.empik.coupon.adapter.out.persistence;

import api.empik.coupon.application.port.out.CouponRepository;
import api.empik.coupon.application.port.out.RedemptionRepository;
import api.empik.coupon.domain.exception.AlreadyRedeemedException;
import api.empik.coupon.domain.exception.CouponAlreadyExistsException;
import api.empik.coupon.domain.model.*;
import api.empik.coupon.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;

class CouponPersistenceAdapterTest extends PostgresIntegrationTest {

    @Autowired CouponRepository couponRepository;
    @Autowired RedemptionRepository redemptionRepository;

    private Coupon persistCoupon(String code, int max) {
        return couponRepository.save(
                Coupon.newCoupon(CouponCode.of(code), max, CountryCode.of("PL"), Instant.now()));
    }

    @Test
    void savesAndFindsByNormalizedCode() {
        persistCoupon("VERANO", 3);
        assertThat(couponRepository.findByCode(CouponCode.of("verano"))).isPresent();
        assertThat(couponRepository.findByCode(CouponCode.of("VERANO"))).isPresent();
    }

    @Test
    void duplicateCodeThrows() {
        persistCoupon("DUP", 1);
        assertThatThrownBy(() -> persistCoupon("dup", 1))
                .isInstanceOf(CouponAlreadyExistsException.class);
    }

    @Test
    void incrementStopsAtMax() {
        persistCoupon("LIMIT2", 2);
        assertThat(couponRepository.incrementUsageIfNotExhausted(CouponCode.of("limit2"))).isTrue();
        assertThat(couponRepository.incrementUsageIfNotExhausted(CouponCode.of("limit2"))).isTrue();
        assertThat(couponRepository.incrementUsageIfNotExhausted(CouponCode.of("limit2"))).isFalse();
    }

    @Test
    void duplicateRedemptionThrows() {
        Coupon c = persistCoupon("ONCE", 5);
        redemptionRepository.save(Redemption.of(c.id(), UserId.of("u1"), CountryCode.of("PL"), Instant.now()));
        assertThatThrownBy(() -> redemptionRepository.save(
                Redemption.of(c.id(), UserId.of("u1"), CountryCode.of("PL"), Instant.now())))
                .isInstanceOf(AlreadyRedeemedException.class);
    }

    @Test
    void redemptionForUnknownCouponIsNotMappedToAlreadyRedeemed() {
        assertThatThrownBy(() -> redemptionRepository.save(
                Redemption.of(999_999L, UserId.of("ghost"), CountryCode.of("PL"), Instant.now())))
                .isNotInstanceOf(AlreadyRedeemedException.class);
    }
}
