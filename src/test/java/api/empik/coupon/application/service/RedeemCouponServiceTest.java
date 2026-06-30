package api.empik.coupon.application.service;

import api.empik.coupon.application.port.in.command.RedeemCouponUseCase.RedeemCouponCommand;
import api.empik.coupon.application.port.in.command.RedeemCouponUseCase.RedemptionResult;
import api.empik.coupon.application.port.out.CouponRepository;
import api.empik.coupon.application.port.out.GeoIpProvider;
import api.empik.coupon.application.port.out.RedemptionRepository;
import api.empik.coupon.domain.exception.*;
import api.empik.coupon.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class RedeemCouponServiceTest {

    private CouponRepository couponRepository;
    private RedemptionRepository redemptionRepository;
    private GeoIpProvider geoIpProvider;
    private RedeemCouponService service;

    @BeforeEach
    void setUp() {
        couponRepository = mock(CouponRepository.class);
        redemptionRepository = mock(RedemptionRepository.class);
        geoIpProvider = mock(GeoIpProvider.class);
        service = new RedeemCouponService(couponRepository, redemptionRepository, geoIpProvider);
    }

    private Coupon coupon(int max, int current) {
        return new Coupon(1L, CouponCode.of("wiosna"), Instant.now(), max, current, CountryCode.of("PL"));
    }

    @Test
    void redeemsSuccessfully() {
        when(geoIpProvider.resolveCountry("1.2.3.4")).thenReturn(CountryCode.of("PL"));
        when(couponRepository.findByCode(CouponCode.of("WIOSNA")))
                .thenReturn(Optional.of(coupon(5, 2)))
                .thenReturn(Optional.of(coupon(5, 3)));
        when(couponRepository.incrementUsageIfNotExhausted(CouponCode.of("WIOSNA"))).thenReturn(true);

        RedemptionResult result = service.redeem(new RedeemCouponCommand("WIOSNA", "user-1", "1.2.3.4"));

        assertThat(result.code()).isEqualTo("wiosna");
        assertThat(result.country()).isEqualTo("PL");
        assertThat(result.remainingUses()).isEqualTo(2); // max 5 - 3 current after increment
        // redemption inserted BEFORE the usage increment
        InOrder inOrder = inOrder(redemptionRepository, couponRepository);
        inOrder.verify(redemptionRepository).save(any(Redemption.class));
        inOrder.verify(couponRepository).incrementUsageIfNotExhausted(CouponCode.of("WIOSNA"));
    }

    @Test
    void throwsWhenCouponMissing() {
        when(geoIpProvider.resolveCountry("1.2.3.4")).thenReturn(CountryCode.of("PL"));
        when(couponRepository.findByCode(CouponCode.of("nope"))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.redeem(new RedeemCouponCommand("nope", "u", "1.2.3.4")))
                .isInstanceOf(CouponNotFoundException.class);
        verifyNoInteractions(redemptionRepository);
    }

    @Test
    void throwsWhenCountryNotAllowed() {
        when(geoIpProvider.resolveCountry("9.9.9.9")).thenReturn(CountryCode.of("DE"));
        when(couponRepository.findByCode(CouponCode.of("wiosna"))).thenReturn(Optional.of(coupon(5, 0)));

        assertThatThrownBy(() -> service.redeem(new RedeemCouponCommand("wiosna", "u", "9.9.9.9")))
                .isInstanceOf(CountryNotAllowedException.class);
        verifyNoInteractions(redemptionRepository);
        verify(couponRepository, never()).incrementUsageIfNotExhausted(any());
    }

    @Test
    void throwsExhaustedWhenIncrementReturnsFalse() {
        when(geoIpProvider.resolveCountry("1.2.3.4")).thenReturn(CountryCode.of("PL"));
        when(couponRepository.findByCode(CouponCode.of("wiosna"))).thenReturn(Optional.of(coupon(5, 5)));
        when(couponRepository.incrementUsageIfNotExhausted(CouponCode.of("wiosna"))).thenReturn(false);

        assertThatThrownBy(() -> service.redeem(new RedeemCouponCommand("wiosna", "u", "1.2.3.4")))
                .isInstanceOf(CouponExhaustedException.class);
    }

    @Test
    void propagatesAlreadyRedeemed() {
        when(geoIpProvider.resolveCountry("1.2.3.4")).thenReturn(CountryCode.of("PL"));
        when(couponRepository.findByCode(CouponCode.of("wiosna"))).thenReturn(Optional.of(coupon(5, 0)));
        doThrow(new AlreadyRedeemedException("wiosna", "u"))
                .when(redemptionRepository).save(any(Redemption.class));

        assertThatThrownBy(() -> service.redeem(new RedeemCouponCommand("wiosna", "u", "1.2.3.4")))
                .isInstanceOf(AlreadyRedeemedException.class);
        verify(couponRepository, never()).incrementUsageIfNotExhausted(any());
    }
}
