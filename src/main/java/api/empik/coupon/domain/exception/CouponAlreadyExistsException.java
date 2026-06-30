package api.empik.coupon.domain.exception;

public class CouponAlreadyExistsException extends RuntimeException {
    private final String code;
    public CouponAlreadyExistsException(String code) {
        super("Coupon already exists: " + code);
        this.code = code;
    }
    public String code() { return code; }
}
