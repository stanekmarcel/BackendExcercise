package api.empik.coupon.domain.exception;

public class AlreadyRedeemedException extends RuntimeException {
    private final String code;
    private final String userId;
    public AlreadyRedeemedException(String code, String userId) {
        super("Coupon " + code + " already redeemed by user " + userId);
        this.code = code;
        this.userId = userId;
    }
    public String code() { return code; }
    public String userId() { return userId; }
}
