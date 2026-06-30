package api.empik.coupon.adapter.in.web;

import api.empik.coupon.application.port.out.GeoIpResolutionException;
import api.empik.coupon.domain.exception.AlreadyRedeemedException;
import api.empik.coupon.domain.exception.CountryNotAllowedException;
import api.empik.coupon.domain.exception.CouponAlreadyExistsException;
import api.empik.coupon.domain.exception.CouponExhaustedException;
import api.empik.coupon.domain.exception.CouponNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(CouponNotFoundException.class)
    ProblemDetail handleNotFound(CouponNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "COUPON_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(CouponExhaustedException.class)
    ProblemDetail handleExhausted(CouponExhaustedException ex) {
        return problem(HttpStatus.CONFLICT, "COUPON_EXHAUSTED", ex.getMessage());
    }

    @ExceptionHandler(AlreadyRedeemedException.class)
    ProblemDetail handleAlreadyRedeemed(AlreadyRedeemedException ex) {
        return problem(HttpStatus.CONFLICT, "ALREADY_REDEEMED", ex.getMessage());
    }

    @ExceptionHandler(CountryNotAllowedException.class)
    ProblemDetail handleCountry(CountryNotAllowedException ex) {
        return problem(HttpStatus.FORBIDDEN, "COUNTRY_NOT_ALLOWED", ex.getMessage());
    }

    @ExceptionHandler(CouponAlreadyExistsException.class)
    ProblemDetail handleExists(CouponAlreadyExistsException ex) {
        return problem(HttpStatus.CONFLICT, "COUPON_ALREADY_EXISTS", ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        return problem(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", ex.getMessage());
    }

    @ExceptionHandler(GeoIpResolutionException.class)
    ProblemDetail handleGeoIp(GeoIpResolutionException ex) {
        return problem(HttpStatus.BAD_GATEWAY, "GEOIP_UNAVAILABLE", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleBeanValidation(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + " " + fe.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("Validation failed");
        return problem(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", detail);
    }

    private ProblemDetail problem(HttpStatus status, String reason, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(status.getReasonPhrase());
        pd.setProperty("reason", reason);
        return pd;
    }
}
