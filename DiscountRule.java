package pealmart.pricing;

import java.math.BigDecimal;

/**
 * Strategy (behavioral) for ONE discount rule used by UC16.
 * Return the discount AMOUNT for the given subtotal, or zero when the rule does not apply.
 * To add a new rule: create one new class implementing this interface and register it in
 * {@link PricingStrategyFactory}; no other class changes.
 */
@FunctionalInterface
public interface DiscountRule {
    BigDecimal discountFor(BigDecimal subtotal);
    default String name() { String n = getClass().getSimpleName(); return n.isEmpty() ? getClass().getName() : n; }
}
