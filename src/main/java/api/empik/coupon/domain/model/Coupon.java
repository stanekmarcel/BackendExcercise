package api.empik.coupon.domain.model;

import java.time.Instant;
import java.util.Objects;

public final class Coupon {
    private final Long id;
    private final CouponCode code;
    private final Instant createdAt;
    private final int maxUses;
    private final int currentUses;
    private final CountryCode country;

    public Coupon(Long id, CouponCode code, Instant createdAt, int maxUses, int currentUses, CountryCode country) {
        this.code = Objects.requireNonNull(code, "code");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.country = Objects.requireNonNull(country, "country");
        if (maxUses < 1) {
            throw new IllegalArgumentException("maxUses must be >= 1");
        }
        if (currentUses < 0 || currentUses > maxUses) {
            throw new IllegalArgumentException("currentUses must be within [0, maxUses]");
        }
        this.id = id;
        this.maxUses = maxUses;
        this.currentUses = currentUses;
    }

    public static Coupon newCoupon(CouponCode code, int maxUses, CountryCode country, Instant createdAt) {
        return new Coupon(null, code, createdAt, maxUses, 0, country);
    }

    public boolean isExhausted() {
        return currentUses >= maxUses;
    }

    public boolean isValidForCountry(CountryCode candidate) {
        Objects.requireNonNull(candidate, "candidate");
        return country.equals(candidate);
    }

    public Long id() { return id; }
    public CouponCode code() { return code; }
    public Instant createdAt() { return createdAt; }
    public int maxUses() { return maxUses; }
    public int currentUses() { return currentUses; }
    public CountryCode country() { return country; }
}
