package api.empik.coupon.application.service;

import api.empik.coupon.application.port.in.query.CouponSummary;
import api.empik.coupon.application.port.in.query.GetCouponUseCase;
import api.empik.coupon.application.port.out.CouponReadModelRepository;
import api.empik.coupon.domain.exception.CouponNotFoundException;
import api.empik.coupon.domain.model.CouponCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetCouponService implements GetCouponUseCase {

    private final CouponReadModelRepository readRepository;

    public GetCouponService(CouponReadModelRepository readRepository) {
        this.readRepository = readRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CouponSummary getByCode(String code) {
        String normalized = CouponCode.of(code).value();
        return readRepository.findByCode(normalized)
                .orElseThrow(() -> new CouponNotFoundException(normalized));
    }
}
