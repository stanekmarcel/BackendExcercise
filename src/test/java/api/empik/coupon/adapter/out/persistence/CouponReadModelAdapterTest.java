package api.empik.coupon.adapter.out.persistence;

import api.empik.coupon.application.port.in.query.CouponSummary;
import api.empik.coupon.application.port.out.CouponReadModelRepository;
import api.empik.coupon.application.port.out.CouponRepository;
import api.empik.coupon.domain.model.Coupon;
import api.empik.coupon.domain.model.CountryCode;
import api.empik.coupon.domain.model.CouponCode;
import api.empik.coupon.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CouponReadModelAdapterTest extends PostgresIntegrationTest {

    @Autowired CouponRepository couponRepository;
    @Autowired CouponReadModelRepository readRepository;

    @Test
    void projectsSummaryWithDerivedRemaining() {
        couponRepository.save(
                Coupon.newCoupon(CouponCode.of("VERANO"), 5, CountryCode.of("PL"), Instant.now()));
        couponRepository.incrementUsageIfNotExhausted(CouponCode.of("verano"));
        couponRepository.incrementUsageIfNotExhausted(CouponCode.of("verano"));

        Optional<CouponSummary> result = readRepository.findByCode("verano");

        assertThat(result).isPresent();
        CouponSummary summary = result.get();
        assertThat(summary.code()).isEqualTo("verano");
        assertThat(summary.createdAt()).isNotNull();
        assertThat(summary.maxUses()).isEqualTo(5);
        assertThat(summary.currentUses()).isEqualTo(2);
        assertThat(summary.remainingUses()).isEqualTo(3);
        assertThat(summary.country()).isEqualTo("PL");
    }

    @Test
    void emptyWhenAbsent() {
        assertThat(readRepository.findByCode("nope")).isEmpty();
    }
}
