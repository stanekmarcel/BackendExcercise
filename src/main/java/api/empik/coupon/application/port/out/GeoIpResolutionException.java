package api.empik.coupon.application.port.out;

public class GeoIpResolutionException extends RuntimeException {
    public GeoIpResolutionException(String message) {
        super(message);
    }

    public GeoIpResolutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
