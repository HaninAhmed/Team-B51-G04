package pealmart.pricing;

import pealmart.domain.SaleLine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.function.Supplier;

/**
 * UC15 (Calculate Payable Amount) + UC16 (Apply Discount and Tax Rules).
 * Concrete PricingStrategy that combines any number of {@link DiscountRule}s and {@link TaxRule}s.
 * Discounts are applied to the subtotal; tax is applied to the discounted amount.
 * No rules (or rules that do not apply) give zero. A rule that fails or returns an invalid amount
 * causes a {@link PricingPolicyException}; amounts are never invented.
 */
public class RuleBasedPricingStrategy implements PricingStrategy {
    private final List<DiscountRule> discountRules;
    private final List<TaxRule> taxRules;

    public RuleBasedPricingStrategy(List<DiscountRule> discountRules, List<TaxRule> taxRules) {
        this.discountRules = discountRules == null ? List.of() : List.copyOf(discountRules);
        this.taxRules = taxRules == null ? List.of() : List.copyOf(taxRules);
    }

    @Override public PricingResult calculate(List<SaleLine> lines) {
        if (lines == null || lines.isEmpty()) throw new IllegalArgumentException("Cannot calculate a sale with no valid items.");
        BigDecimal subtotal = money(lines.stream().map(SaleLine::getLineSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add));

        BigDecimal discount = BigDecimal.ZERO;
        for (DiscountRule rule : discountRules) discount = discount.add(evaluate(rule.name(), () -> rule.discountFor(subtotal)));
        discount = money(discount);
        if (discount.compareTo(subtotal) > 0) throw new PricingPolicyException("Discount rules give a discount larger than the subtotal. Check the pricing policy.");

        BigDecimal taxable = subtotal.subtract(discount);
        BigDecimal tax = BigDecimal.ZERO;
        for (TaxRule rule : taxRules) tax = tax.add(evaluate(rule.name(), () -> rule.taxFor(taxable)));
        tax = money(tax);

        return new PricingResult(subtotal, discount, tax, money(taxable.add(tax)));
    }

    private static BigDecimal evaluate(String ruleName, Supplier<BigDecimal> rule) {
        BigDecimal amount;
        try { amount = rule.get(); }
        catch (PricingPolicyException e) { throw e; }
        catch (RuntimeException e) { throw new PricingPolicyException("Pricing rule '" + ruleName + "' could not be evaluated: " + e.getMessage(), e); }
        if (amount == null || amount.signum() < 0) throw new PricingPolicyException("Pricing rule '" + ruleName + "' returned an invalid amount.");
        return amount;
    }

    private static BigDecimal money(BigDecimal v) { return v.setScale(2, RoundingMode.HALF_UP); }
}
