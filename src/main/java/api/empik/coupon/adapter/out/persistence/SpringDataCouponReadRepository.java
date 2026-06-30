package api.empik.coupon.adapter.out.persistence;

import api.empik.coupon.application.port.in.query.CouponSummary;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Read-only repository for the query side. Projects directly into the {@link CouponSummary}
 * read model via a JPQL constructor expression — the Coupon aggregate is never materialized.
 */
public interface SpringDataCouponReadRepository extends Repository<CouponEntity, Long> {

    @Query("""
            SELECT new api.empik.coupon.application.port.in.query.CouponSummary(
                       c.code, c.createdAt, c.maxUses, c.currentUses,
                       c.maxUses - c.currentUses, c.country)
              FROM CouponEntity c
             WHERE c.code = :code
            """)
    Optional<CouponSummary> findSummaryByCode(@Param("code") String code);
}
