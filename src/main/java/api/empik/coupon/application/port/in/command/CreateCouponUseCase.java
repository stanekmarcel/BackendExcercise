package api.empik.coupon.application.port.in.command;

import api.empik.coupon.domain.model.Coupon;
import java.time.Instant;

public interface CreateCouponUseCase {

    CouponView create(CreateCouponCommand command);

    record CreateCouponCommand(String code, int maxUses, String country) {}

    record CouponView(long id, String code, Instant createdAt, int maxUses, int currentUses, String country) {
        public static CouponView from(Coupon coupon) {
            return new CouponView(
                    coupon.id(),
                    coupon.code().value(),
                    coupon.createdAt(),
                    coupon.maxUses(),
                    coupon.currentUses(),
                    coupon.country().value());
        }
    }
}
