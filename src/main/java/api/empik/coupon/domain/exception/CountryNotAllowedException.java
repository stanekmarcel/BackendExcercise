package api.empik.coupon.domain.exception;

public class CountryNotAllowedException extends RuntimeException {
    private final String code;
    private final String country;
    public CountryNotAllowedException(String code, String country) {
        super("Coupon " + code + " is not valid for country " + country);
        this.code = code;
        this.country = country;
    }
    public String code() { return code; }
    public String country() { return country; }
}
