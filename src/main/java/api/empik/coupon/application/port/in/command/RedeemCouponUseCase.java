package api.empik.coupon.application.port.in.command;

import java.time.Instant;

public interface RedeemCouponUseCase {

    RedemptionResult redeem(RedeemCouponCommand command);

    record RedeemCouponCommand(String code, String userId, String ipAddress) {}

    record RedemptionResult(String code, String userId, String country, Instant redeemedAt, int remainingUses) {}
}
