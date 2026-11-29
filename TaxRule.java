package pealmart.pricing;

import java.math.BigDecimal;

/** Strategy (behavioral) for ONE tax rule used by UC16. Return the tax AMOUNT for the taxable amount (after discount). */
@FunctionalInterface
public interface TaxRule {
    BigDecimal taxFor(BigDecimal taxableAmount);
    default String name() { String n = getClass().getSimpleName(); return n.isEmpty() ? getClass().getName() : n; }
}
