package api.empik.coupon.adapter.in.web.dto;

import api.empik.coupon.application.port.in.command.CreateCouponUseCase.CouponView;
import java.time.Instant;

public record CouponResponse(long id, String code, Instant createdAt, int maxUses, int currentUses, String country) {
    public static CouponResponse from(CouponView v) {
        return new CouponResponse(v.id(), v.code(), v.createdAt(), v.maxUses(), v.currentUses(), v.country());
    }
}
