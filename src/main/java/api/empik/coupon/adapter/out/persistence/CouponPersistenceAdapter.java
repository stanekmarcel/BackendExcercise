package api.empik.coupon.adapter.out.persistence;

import api.empik.coupon.application.port.out.CouponRepository;
import api.empik.coupon.domain.exception.CouponAlreadyExistsException;
import api.empik.coupon.domain.model.Coupon;
import api.empik.coupon.domain.model.CouponCode;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;

@Component
public class CouponPersistenceAdapter implements CouponRepository {

    private final SpringDataCouponRepository repository;

    public CouponPersistenceAdapter(SpringDataCouponRepository repository) {
        this.repository = repository;
    }

    @Override
    public Coupon save(Coupon coupon) {
        try {
            CouponEntity saved = repository.saveAndFlush(CouponPersistenceMapper.toEntity(coupon));
            return CouponPersistenceMapper.toDomain(saved);
        } catch (DataIntegrityViolationException ex) {
            if (isConstraint(ex, "uq_coupon_code")) {
                throw new CouponAlreadyExistsException(coupon.code().value());
            }
            throw ex;
        }
    }

    private static boolean isConstraint(DataIntegrityViolationException ex, String constraintName) {
        Throwable cause = ex.getCause();
        if (cause instanceof org.hibernate.exception.ConstraintViolationException cve) {
            String name = cve.getConstraintName();
            if (name != null && name.toLowerCase(Locale.ROOT).contains(constraintName.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        // Fallback: the constraint name often appears in the message text (e.g. Postgres detail)
        String msg = ex.getMostSpecificCause().getMessage();
        return msg != null && msg.toLowerCase(Locale.ROOT).contains(constraintName.toLowerCase(Locale.ROOT));
    }

    @Override
    public Optional<Coupon> findByCode(CouponCode code) {
        return repository.findByCode(code.value()).map(CouponPersistenceMapper::toDomain);
    }

    @Override
    public boolean incrementUsageIfNotExhausted(CouponCode code) {
        return repository.incrementUsageIfNotExhausted(code.value()) == 1;
    }
}
