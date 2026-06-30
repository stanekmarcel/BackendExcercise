package api.empik.coupon.domain.exception;

public class CouponNotFoundException extends RuntimeException {
    private final String code;
    public CouponNotFoundException(String code) {
        super("Coupon not found: " + code);
        this.code = code;
    }
    public String code() { return code; }
}
