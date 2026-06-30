package api.empik.coupon.domain.model;

import java.util.Locale;
import java.util.Objects;

public final class CouponCode {
    private final String value;

    private CouponCode(String value) {
        this.value = value;
    }

    public static CouponCode of(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Coupon code must not be blank");
        }
        return new CouponCode(raw.trim().toLowerCase(Locale.ROOT));
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CouponCode c && value.equals(c.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
