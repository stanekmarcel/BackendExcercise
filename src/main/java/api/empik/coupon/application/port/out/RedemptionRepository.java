package api.empik.coupon.application.port.out;

import api.empik.coupon.domain.model.Redemption;

public interface RedemptionRepository {

    /** Persists a redemption. Throws AlreadyRedeemedException if (couponId, userId) already exists. */
    void save(Redemption redemption);
}
