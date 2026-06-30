package api.empik.coupon.application.port.in.query;

import java.time.Instant;

/**
 * Read model for coupon queries. Built directly from the persistence projection on the read path,
 * independent of the {@code Coupon} write aggregate. {@code remainingUses} is derived at read time.
 */
public record CouponSummary(
        String code,
        Instant createdAt,
        int maxUses,
        int currentUses,
        int remainingUses,
        String country) {
}
