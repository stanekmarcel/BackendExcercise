package api.empik.coupon.application.port.in.query;

public interface GetCouponUseCase {

    /**
     * Returns the read model for the coupon with the given code (case-insensitive).
     * @throws api.empik.coupon.domain.exception.CouponNotFoundException if no such coupon exists.
     */
    CouponSummary getByCode(String code);
}
