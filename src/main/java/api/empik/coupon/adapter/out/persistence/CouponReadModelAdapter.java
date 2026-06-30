package api.empik.coupon.adapter.out.persistence;

import api.empik.coupon.application.port.in.query.CouponSummary;
import api.empik.coupon.application.port.out.CouponReadModelRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CouponReadModelAdapter implements CouponReadModelRepository {

    private final SpringDataCouponReadRepository repository;

    public CouponReadModelAdapter(SpringDataCouponReadRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<CouponSummary> findByCode(String normalizedCode) {
        return repository.findSummaryByCode(normalizedCode);
    }
}
