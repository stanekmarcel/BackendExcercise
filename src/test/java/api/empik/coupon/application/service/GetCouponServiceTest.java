package api.empik.coupon.application.service;

import api.empik.coupon.application.port.in.query.CouponSummary;
import api.empik.coupon.application.port.out.CouponReadModelRepository;
import api.empik.coupon.domain.exception.CouponNotFoundException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class GetCouponServiceTest {

    private final CouponReadModelRepository readRepository = mock(CouponReadModelRepository.class);
    private final GetCouponService service = new GetCouponService(readRepository);

    @Test
    void returnsSummaryWhenFound() {
        CouponSummary summary = new CouponSummary("wiosna", Instant.now(), 10, 3, 7, "PL");
        when(readRepository.findByCode("wiosna")).thenReturn(Optional.of(summary));

        CouponSummary result = service.getByCode("WIOSNA");

        assertThat(result.code()).isEqualTo("wiosna");
        assertThat(result.remainingUses()).isEqualTo(7);
        assertThat(result.maxUses()).isEqualTo(10);
        assertThat(result.currentUses()).isEqualTo(3);
        assertThat(result.country()).isEqualTo("PL");
        verify(readRepository).findByCode("wiosna");
    }

    @Test
    void throwsWhenMissing() {
        when(readRepository.findByCode("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getByCode("GHOST"))
                .isInstanceOf(CouponNotFoundException.class);
        verify(readRepository).findByCode("ghost"); // proves normalization on the negative path too
    }
}
