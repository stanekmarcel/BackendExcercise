package api.empik.coupon.domain.model;

import java.util.Objects;

public final class UserId {
    private final String value;

    private UserId(String value) {
        this.value = value;
    }

    public static UserId of(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("User id must not be blank");
        }
        return new UserId(raw.trim());
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof UserId u && value.equals(u.value);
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
