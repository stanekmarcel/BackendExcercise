package api.empik.coupon.domain.model;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public final class CountryCode {
    private static final Pattern ALPHA2 = Pattern.compile("^[A-Za-z]{2}$");
    private final String value;

    private CountryCode(String value) {
        this.value = value;
    }

    public static CountryCode of(String raw) {
        String trimmed = raw == null ? null : raw.trim();
        if (trimmed == null || !ALPHA2.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Country must be an ISO 3166-1 alpha-2 code");
        }
        return new CountryCode(trimmed.toUpperCase(Locale.ROOT));
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CountryCode c && value.equals(c.value);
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
