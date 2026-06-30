package api.empik.coupon;

import api.empik.coupon.adapter.out.persistence.SpringDataRedemptionRepository;
import api.empik.coupon.application.port.in.command.RedeemCouponUseCase;
import api.empik.coupon.application.port.in.command.RedeemCouponUseCase.RedeemCouponCommand;
import api.empik.coupon.application.port.out.CouponRepository;
import api.empik.coupon.domain.exception.AlreadyRedeemedException;
import api.empik.coupon.domain.exception.CouponExhaustedException;
import api.empik.coupon.domain.model.*;
import api.empik.coupon.support.PostgresIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class RedeemConcurrencyIntegrationTest extends PostgresIntegrationTest {

    @Autowired RedeemCouponUseCase redeemCouponUseCase;
    @Autowired CouponRepository couponRepository;
    @Autowired SpringDataRedemptionRepository redemptionRepository;

    @BeforeEach
    void stubGeoIp() {
        when(geoIpProvider.resolveCountry(anyString())).thenReturn(CountryCode.of("PL"));
    }

    @Test
    void exactlyMaxUsesSucceedUnderConcurrency() throws Exception {
        int maxUses = 50;
        int attempts = 200;
        couponRepository.save(Coupon.newCoupon(CouponCode.of("RUSH"), maxUses, CountryCode.of("PL"), Instant.now()));

        ExecutorService pool = Executors.newFixedThreadPool(32);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger exhausted = new AtomicInteger();
        CompletionService<Void> cs = new ExecutorCompletionService<>(pool);

        for (int i = 0; i < attempts; i++) {
            final String user = "user-" + i;       // distinct users → per-user limit never trips here
            cs.submit(() -> {
                start.await();
                try {
                    redeemCouponUseCase.redeem(new RedeemCouponCommand("RUSH", user, "1.2.3.4"));
                    success.incrementAndGet();
                } catch (CouponExhaustedException e) {
                    exhausted.incrementAndGet();
                }
                return null;
            });
        }
        start.countDown();
        for (int i = 0; i < attempts; i++) {
            cs.take().get();
        }
        pool.shutdown();

        assertThat(success.get()).isEqualTo(maxUses);
        assertThat(exhausted.get()).isEqualTo(attempts - maxUses);
        assertThat(couponRepository.findByCode(CouponCode.of("RUSH")).orElseThrow().currentUses())
                .isEqualTo(maxUses);
        assertThat(redemptionRepository.count()).isEqualTo(maxUses);
    }

    @Test
    void sameUserCanRedeemOnlyOnce() {
        couponRepository.save(Coupon.newCoupon(CouponCode.of("SOLO"), 10, CountryCode.of("PL"), Instant.now()));

        redeemCouponUseCase.redeem(new RedeemCouponCommand("SOLO", "same-user", "1.2.3.4"));

        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                        redeemCouponUseCase.redeem(new RedeemCouponCommand("SOLO", "same-user", "1.2.3.4")))
                .isInstanceOf(AlreadyRedeemedException.class);

        assertThat(couponRepository.findByCode(CouponCode.of("SOLO")).orElseThrow().currentUses())
                .isEqualTo(1); // duplicate attempt consumed no slot
    }
}
