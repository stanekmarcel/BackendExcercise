package api.empik.coupon.application.port.out;

import api.empik.coupon.domain.model.Coupon;
import api.empik.coupon.domain.model.CouponCode;
import java.util.Optional;

public interface CouponRepository {

    /** Persists a new coupon. Implementations throw CouponAlreadyExistsException on duplicate code. */
    Coupon save(Coupon coupon);

    Optional<Coupon> findByCode(CouponCode code);

    /**
     * Atomically increments usage iff the coupon exists and currentUses < maxUses.
     * @return true if a slot was consumed, false if the coupon was already exhausted.
     */
    boolean incrementUsageIfNotExhausted(CouponCode code);
}
