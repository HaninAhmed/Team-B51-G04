package pealmart.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Discount of a fixed percentage of the subtotal (rate 0.10 = 10%). A rate of zero means "no discount". */
public class PercentageDiscountRule implements DiscountRule {
    private final BigDecimal rate;
    public PercentageDiscountRule(BigDecimal rate) { this.rate = Rates.validate(rate, "Discount rate"); }
    @Override public BigDecimal discountFor(BigDecimal subtotal) { return subtotal.multiply(rate).setScale(2, RoundingMode.HALF_UP); }
}
