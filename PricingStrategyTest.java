package pealmart.pricing;

import org.junit.jupiter.api.Test;
import pealmart.domain.SaleLine;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PricingStrategyTest {
	private static SaleLine line(String id, int qty, String price) {
		return new SaleLine(id, "BC" + id, "Item " + id, qty, new BigDecimal(price));
	}

	private static BigDecimal bd(String s) {
		return new BigDecimal(s);
	}

	@Test
	void noRulesGivesZeroDiscountAndZeroTax() {
		PricingResult r = new RuleBasedPricingStrategy(List.of(), List.of()).calculate(List.of(line("A", 2, "10")));
		assertEquals(bd("20.00"), r.subtotal());
		assertEquals(bd("0.00"), r.discount());
		assertEquals(bd("0.00"), r.tax());
		assertEquals(bd("20.00"), r.total());
	}

	@Test
	void taxIsCalculatedOnTheDiscountedAmount() {
		PricingResult r = new DefaultPricingStrategy(bd("0.10"), bd("0.05")).calculate(List.of(line("A", 2, "10")));
		assertEquals(bd("2.00"), r.discount());
		assertEquals(bd("0.90"), r.tax());
		assertEquals(bd("18.90"), r.total());
	}

	@Test
	void thresholdDiscountAppliesOnlyAtOrAboveTheMinimumSubtotal() {
		PricingStrategy s = new RuleBasedPricingStrategy(List.of(new ThresholdDiscountRule(bd("50.00"), bd("0.10"))),
				List.of());
		assertEquals(bd("0.00"), s.calculate(List.of(line("A", 1, "49.99"))).discount()); // below threshold
		assertEquals(bd("5.00"), s.calculate(List.of(line("A", 1, "50.00"))).discount()); // exactly at threshold
		assertEquals(bd("45.00"), s.calculate(List.of(line("A", 1, "50.00"))).total());
	}

	@Test
	void multipleLinesAreSummedAndMoneyIsRoundedHalfUp() {
		PricingResult r = new RuleBasedPricingStrategy(List.of(), List.of(new PercentageTaxRule(bd("0.10"))))
				.calculate(List.of(line("A", 3, "0.35")));
		assertEquals(bd("1.05"), r.subtotal());
		assertEquals(bd("0.11"), r.tax());
		assertEquals(bd("1.16"), r.total()); // 0.105 -> 0.11
		PricingResult two = new DefaultPricingStrategy(BigDecimal.ZERO, BigDecimal.ZERO)
				.calculate(List.of(line("A", 2, "8.50"), line("B", 3, "2.00")));
		assertEquals(bd("23.00"), two.total());
	}

	@Test
	void emptySaleIsRejected() {
		PricingStrategy s = new DefaultPricingStrategy(BigDecimal.ZERO, BigDecimal.ZERO);
		assertThrows(IllegalArgumentException.class, () -> s.calculate(List.of()));
		assertThrows(IllegalArgumentException.class, () -> s.calculate(null));
	}

	@Test
	void invalidRatesAreRejected() {
		assertThrows(IllegalArgumentException.class, () -> new DefaultPricingStrategy(bd("1.5"), BigDecimal.ZERO));
		assertThrows(IllegalArgumentException.class, () -> new DefaultPricingStrategy(BigDecimal.ZERO, bd("-0.1")));
		assertThrows(IllegalArgumentException.class, () -> new DefaultPricingStrategy(null, BigDecimal.ZERO));
		assertThrows(IllegalArgumentException.class, () -> new ThresholdDiscountRule(bd("-1"), bd("0.1")));
	}

	@Test
	void failingRuleSignalsPolicyErrorInsteadOfInventingAmounts() {
		DiscountRule broken = subtotal -> {
			throw new IllegalStateException("rule data missing");
		};
		PricingStrategy s = new RuleBasedPricingStrategy(List.of(broken), List.of());
		assertThrows(PricingPolicyException.class, () -> s.calculate(List.of(line("A", 1, "10"))));
	}

	@Test
	void negativeOrOversizedDiscountIsAPolicyError() {
		PricingStrategy negative = new RuleBasedPricingStrategy(List.of(subtotal -> bd("-1")), List.of());
		PricingStrategy tooBig = new RuleBasedPricingStrategy(List.of(subtotal -> subtotal.add(BigDecimal.ONE)),
				List.of());
		assertThrows(PricingPolicyException.class, () -> negative.calculate(List.of(line("A", 1, "10"))));
		assertThrows(PricingPolicyException.class, () -> tooBig.calculate(List.of(line("A", 1, "10"))));
	}

	/**
	 * NFR3 (Modifiability): a brand-new rule is plugged in without changing any
	 * existing class.
	 */
	@Test
	void newDiscountRuleCanBeAddedWithoutChangingExistingClasses() {
		DiscountRule fixedFiveOffWhenTenOrMoreUnits = new DiscountRule() {
			@Override
			public BigDecimal discountFor(BigDecimal subtotal) {
				return subtotal.compareTo(bd("100")) >= 0 ? bd("5.00") : BigDecimal.ZERO;
			}
		};
		PricingStrategy s = new RuleBasedPricingStrategy(
				List.of(new PercentageDiscountRule(bd("0.10")), fixedFiveOffWhenTenOrMoreUnits),
				List.of(new PercentageTaxRule(bd("0.05"))));
		PricingResult r = s.calculate(List.of(line("A", 10, "10"))); // subtotal 100.00
		assertEquals(bd("15.00"), r.discount()); // 10.00 + 5.00
		assertEquals(bd("4.25"), r.tax()); // 5% of 85.00
		assertEquals(bd("89.25"), r.total());
	}
}
