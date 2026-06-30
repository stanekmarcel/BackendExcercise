package api.empik.coupon.application.service;

import api.empik.coupon.application.port.in.command.RedeemCouponUseCase;
import api.empik.coupon.application.port.out.CouponRepository;
import api.empik.coupon.application.port.out.GeoIpProvider;
import api.empik.coupon.application.port.out.RedemptionRepository;
import api.empik.coupon.domain.exception.CouponExhaustedException;
import api.empik.coupon.domain.exception.CouponNotFoundException;
import api.empik.coupon.domain.exception.CountryNotAllowedException;
import api.empik.coupon.domain.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
public class RedeemCouponService implements RedeemCouponUseCase {

    private final CouponRepository couponRepository;
    private final RedemptionRepository redemptionRepository;
    private final GeoIpProvider geoIpProvider;
    private final Clock clock;

    @Autowired
    public RedeemCouponService(CouponRepository couponRepository,
                               RedemptionRepository redemptionRepository,
                               GeoIpProvider geoIpProvider) {
        this(couponRepository, redemptionRepository, geoIpProvider, Clock.systemUTC());
    }

    RedeemCouponService(CouponRepository couponRepository,
                        RedemptionRepository redemptionRepository,
                        GeoIpProvider geoIpProvider,
                        Clock clock) {
        this.couponRepository = couponRepository;
        this.redemptionRepository = redemptionRepository;
        this.geoIpProvider = geoIpProvider;
        this.clock = clock;
    }

    @Override
    @Transactional
    public RedemptionResult redeem(RedeemCouponCommand command) {
        CouponCode code = CouponCode.of(command.code());
        UserId userId = UserId.of(command.userId());
        CountryCode callerCountry = geoIpProvider.resolveCountry(command.ipAddress());

        Coupon coupon = couponRepository.findByCode(code)
                .orElseThrow(() -> new CouponNotFoundException(code.value()));

        if (!coupon.isValidForCountry(callerCountry)) {
            throw new CountryNotAllowedException(code.value(), callerCountry.value());
        }

        // 1) Claim the per-user slot first; a duplicate throws AlreadyRedeemedException
        //    and rolls back the whole transaction without consuming a global slot.
        Instant now = clock.instant();
        redemptionRepository.save(Redemption.of(coupon.id(), userId, callerCountry, now));

        // 2) Atomically consume a global slot. False => exhausted => rollback (incl. the redemption).
        if (!couponRepository.incrementUsageIfNotExhausted(code)) {
            throw new CouponExhaustedException(code.value());
        }

        // 3) Re-read to get the fresh post-increment count (clearAutomatically = true on the update query).
        Coupon updated = couponRepository.findByCode(code)
                .orElseThrow(() -> new CouponNotFoundException(code.value()));
        int remaining = updated.maxUses() - updated.currentUses();
        return new RedemptionResult(code.value(), userId.value(), callerCountry.value(), now, remaining);
    }
}
