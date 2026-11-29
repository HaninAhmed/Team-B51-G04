package pealmart.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Tax of a fixed percentage of the taxable amount (rate 0.05 = 5%). A rate of zero means "no tax". */
public class PercentageTaxRule implements TaxRule {
    private final BigDecimal rate;
    public PercentageTaxRule(BigDecimal rate) { this.rate = Rates.validate(rate, "Tax rate"); }
    @Override public BigDecimal taxFor(BigDecimal taxableAmount) { return taxableAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP); }
}
