package api.empik.coupon.adapter.out.persistence;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "redemption",
        uniqueConstraints = @UniqueConstraint(name = "uq_redemption_coupon_user",
                columnNames = {"coupon_id", "user_id"}))
public class RedemptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "coupon_id", nullable = false)
    private Long couponId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(nullable = false, length = 2)
    private String country;

    @Column(name = "redeemed_at", nullable = false)
    private Instant redeemedAt;

    protected RedemptionEntity() { }

    public RedemptionEntity(Long couponId, String userId, String country, Instant redeemedAt) {
        this.couponId = couponId;
        this.userId = userId;
        this.country = country;
        this.redeemedAt = redeemedAt;
    }

    public Long getId() { return id; }
    public Long getCouponId() { return couponId; }
    public String getUserId() { return userId; }
    public String getCountry() { return country; }
    public Instant getRedeemedAt() { return redeemedAt; }
}
