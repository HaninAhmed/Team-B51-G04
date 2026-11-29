package pealmart.pricing;

import java.math.BigDecimal;

/** Shared validation for rates expressed as decimals between 0 and 1. */
final class Rates {
    private Rates() { }
    static BigDecimal validate(BigDecimal rate, String label) {
        if (rate == null || rate.signum() < 0 || rate.compareTo(BigDecimal.ONE) > 0)
            throw new IllegalArgumentException(label + " must be between 0 and 1.");
        return rate;
    }
}
