package pealmart.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Percentage discount that applies only when the subtotal reaches a minimum amount; otherwise the discount is zero. */
public class ThresholdDiscountRule implements DiscountRule {
    private final BigDecimal minimumSubtotal, rate;
    public ThresholdDiscountRule(BigDecimal minimumSubtotal, BigDecimal rate) {
        if (minimumSubtotal == null || minimumSubtotal.signum() < 0) throw new IllegalArgumentException("Minimum subtotal must be zero or greater.");
        this.minimumSubtotal = minimumSubtotal; this.rate = Rates.validate(rate, "Discount rate");
    }
    @Override public BigDecimal discountFor(BigDecimal subtotal) {
        return subtotal.compareTo(minimumSubtotal) >= 0 ? subtotal.multiply(rate).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
    }
}
