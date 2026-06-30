package api.empik.coupon.adapter.out.persistence;

import api.empik.coupon.domain.model.*;

final class CouponPersistenceMapper {

    private CouponPersistenceMapper() { }

    static Coupon toDomain(CouponEntity e) {
        return new Coupon(
                e.getId(),
                CouponCode.of(e.getCode()),
                e.getCreatedAt(),
                e.getMaxUses(),
                e.getCurrentUses(),
                CountryCode.of(e.getCountry()));
    }

    static CouponEntity toEntity(Coupon c) {
        return new CouponEntity(
                c.id(),
                c.code().value(),
                c.createdAt(),
                c.maxUses(),
                c.currentUses(),
                c.country().value());
    }
}
