package api.empik.coupon.application.service;

import api.empik.coupon.application.port.in.command.CreateCouponUseCase.CouponView;
import api.empik.coupon.application.port.in.command.CreateCouponUseCase.CreateCouponCommand;
import api.empik.coupon.application.port.out.CouponRepository;
import api.empik.coupon.domain.model.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CreateCouponServiceTest {

    private final CouponRepository couponRepository = mock(CouponRepository.class);
    private final CreateCouponService service = new CreateCouponService(couponRepository);

    @Test
    void createsAndReturnsView() {
        when(couponRepository.save(any(Coupon.class))).thenAnswer(inv -> {
            Coupon c = inv.getArgument(0);
            return new Coupon(42L, c.code(), c.createdAt(), c.maxUses(), c.currentUses(), c.country());
        });

        CouponView view = service.create(new CreateCouponCommand("WIOSNA", 100, "pl"));

        assertThat(view.id()).isEqualTo(42L);
        assertThat(view.code()).isEqualTo("wiosna");   // normalized
        assertThat(view.country()).isEqualTo("PL");
        assertThat(view.maxUses()).isEqualTo(100);
        assertThat(view.currentUses()).isZero();

        verify(couponRepository).save(argThat(c ->
                c.code().equals(CouponCode.of("wiosna")) && c.currentUses() == 0));
    }

    @Test
    void rejectsInvalidCountry() {
        assertThatThrownBy(() -> service.create(new CreateCouponCommand("X", 1, "POL")))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(couponRepository);
    }
}
