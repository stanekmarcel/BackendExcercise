package api.empik.coupon.application.service;

import api.empik.coupon.application.port.in.command.CreateCouponUseCase;
import api.empik.coupon.application.port.out.CouponRepository;
import api.empik.coupon.domain.model.Coupon;
import api.empik.coupon.domain.model.CountryCode;
import api.empik.coupon.domain.model.CouponCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;

@Service
public class CreateCouponService implements CreateCouponUseCase {

    private final CouponRepository couponRepository;
    private final Clock clock;

    @Autowired
    public CreateCouponService(CouponRepository couponRepository) {
        this(couponRepository, Clock.systemUTC());
    }

    CreateCouponService(CouponRepository couponRepository, Clock clock) {
        this.couponRepository = couponRepository;
        this.clock = clock;
    }

    @Override
    public CouponView create(CreateCouponCommand command) {
        Coupon coupon = Coupon.newCoupon(
                CouponCode.of(command.code()),
                command.maxUses(),
                CountryCode.of(command.country()),
                clock.instant());
        return CouponView.from(couponRepository.save(coupon));
    }
}
