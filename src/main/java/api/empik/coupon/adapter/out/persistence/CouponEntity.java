package api.empik.coupon.adapter.out.persistence;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "coupon")
public class CouponEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "max_uses", nullable = false)
    private int maxUses;

    @Column(name = "current_uses", nullable = false)
    private int currentUses;

    @Column(nullable = false, length = 2)
    private String country;

    protected CouponEntity() { }

    public CouponEntity(Long id, String code, Instant createdAt, int maxUses, int currentUses, String country) {
        this.id = id;
        this.code = code;
        this.createdAt = createdAt;
        this.maxUses = maxUses;
        this.currentUses = currentUses;
        this.country = country;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public Instant getCreatedAt() { return createdAt; }
    public int getMaxUses() { return maxUses; }
    public int getCurrentUses() { return currentUses; }
    public String getCountry() { return country; }
}
