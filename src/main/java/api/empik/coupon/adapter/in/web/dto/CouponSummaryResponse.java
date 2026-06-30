package api.empik.coupon.adapter.in.web.dto;

import api.empik.coupon.application.port.in.query.CouponSummary;

import java.time.Instant;

public record CouponSummaryResponse(
        String code,
        Instant createdAt,
        int maxUses,
        int currentUses,
        int remainingUses,
        String country) {

    public static CouponSummaryResponse from(CouponSummary s) {
        return new CouponSummaryResponse(
                s.code(), s.createdAt(), s.maxUses(), s.currentUses(), s.remainingUses(), s.country());
    }
}
