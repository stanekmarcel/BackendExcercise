package api.empik.coupon.domain.exception;

public class CouponExhaustedException extends RuntimeException {
    private final String code;
    public CouponExhaustedException(String code) {
        super("Coupon exhausted: " + code);
        this.code = code;
    }
    public String code() { return code; }
}
