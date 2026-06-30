package api.empik.coupon.adapter.in.web.dto;

import api.empik.coupon.application.port.in.command.RedeemCouponUseCase.RedemptionResult;
import java.time.Instant;

public record RedemptionResponse(String code, String userId, String country, Instant redeemedAt, int remainingUses) {
    public static RedemptionResponse from(RedemptionResult r) {
        return new RedemptionResponse(r.code(), r.userId(), r.country(), r.redeemedAt(), r.remainingUses());
    }
}
