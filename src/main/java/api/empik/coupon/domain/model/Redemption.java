package api.empik.coupon.domain.model;

import java.time.Instant;
import java.util.Objects;

public final class Redemption {
    private final Long couponId;
    private final UserId userId;
    private final CountryCode country;
    private final Instant redeemedAt;

    private Redemption(Long couponId, UserId userId, CountryCode country, Instant redeemedAt) {
        this.couponId = Objects.requireNonNull(couponId, "couponId");
        this.userId = Objects.requireNonNull(userId, "userId");
        this.country = Objects.requireNonNull(country, "country");
        this.redeemedAt = Objects.requireNonNull(redeemedAt, "redeemedAt");
    }

    public static Redemption of(Long couponId, UserId userId, CountryCode country, Instant redeemedAt) {
        return new Redemption(couponId, userId, country, redeemedAt);
    }

    public Long couponId() { return couponId; }
    public UserId userId() { return userId; }
    public CountryCode country() { return country; }
    public Instant redeemedAt() { return redeemedAt; }
}
