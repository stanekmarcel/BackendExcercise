package api.empik.coupon.adapter.out.persistence;

import api.empik.coupon.application.port.out.RedemptionRepository;
import api.empik.coupon.domain.exception.AlreadyRedeemedException;
import api.empik.coupon.domain.model.Redemption;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class RedemptionPersistenceAdapter implements RedemptionRepository {

    private final SpringDataRedemptionRepository repository;

    public RedemptionPersistenceAdapter(SpringDataRedemptionRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(Redemption redemption) {
        try {
            repository.saveAndFlush(new RedemptionEntity(
                    redemption.couponId(),
                    redemption.userId().value(),
                    redemption.country().value(),
                    redemption.redeemedAt()));
        } catch (DataIntegrityViolationException ex) {
            if (isConstraint(ex, "uq_redemption_coupon_user")) {
                throw new AlreadyRedeemedException(
                        String.valueOf(redemption.couponId()), redemption.userId().value());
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
}
