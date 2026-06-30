package api.empik.coupon.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataRedemptionRepository extends JpaRepository<RedemptionEntity, Long> {
}
