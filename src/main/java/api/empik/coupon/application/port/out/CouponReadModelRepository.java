package api.empik.coupon.application.port.out;

import api.empik.coupon.application.port.in.query.CouponSummary;

import java.util.Optional;

/**
 * Read side of the persistence boundary. Returns a denormalized read model directly,
 * bypassing the Coupon aggregate. Separate from the write-side CouponRepository (CQRS).
 */
public interface CouponReadModelRepository {

    Optional<CouponSummary> findByCode(String normalizedCode);
}
