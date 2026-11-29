package pealmart.pricing;

import java.math.BigDecimal;
import java.util.List;

/** Convenience strategy: one flat percentage discount and one flat percentage tax (kept so existing code and tests still work). */
public class DefaultPricingStrategy extends RuleBasedPricingStrategy {
    public DefaultPricingStrategy(BigDecimal discountRate, BigDecimal taxRate) {
        super(List.of(new PercentageDiscountRule(discountRate)), List.of(new PercentageTaxRule(taxRate)));
    }
}
