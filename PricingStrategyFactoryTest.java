package pealmart.pricing;

import org.junit.jupiter.api.Test;
import pealmart.domain.SaleLine;

import java.math.BigDecimal;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;


class PricingStrategyFactoryTest {
	private static final List<SaleLine> SIXTY = List.of(new SaleLine("A", "BA", "Item A", 1, new BigDecimal("60.00")));

	private static Properties props(String... kv) {
		Properties p = new Properties();
		for (int i = 0; i < kv.length; i += 2)
			p.setProperty(kv[i], kv[i + 1]);
		return p;
	}

	@Test
	void buildsThresholdDiscountAndPercentageTaxFromPolicy() {
		PricingStrategy s = PricingStrategyFactory
				.fromProperties(props("discount.type", "threshold", "discount.minSubtotal", "50.00", "discount.rate",
						"0.10", "tax.type", "percentage", "tax.rate", "0.05"));
		PricingResult r = s.calculate(SIXTY);
		assertEquals(new BigDecimal("6.00"), r.discount());
		assertEquals(new BigDecimal("2.70"), r.tax());
		assertEquals(new BigDecimal("56.70"), r.total());
	}

	@Test
	void noneTypesGiveZeroDiscountAndTax() {
		PricingResult r = PricingStrategyFactory.fromProperties(props("discount.type", "none", "tax.type", "none"))
				.calculate(SIXTY);
		assertEquals(new BigDecimal("0.00"), r.discount());
		assertEquals(new BigDecimal("0.00"), r.tax());
		assertEquals(new BigDecimal("60.00"), r.total());
	}

	@Test
	void missingOrInvalidPolicyIsReportedAsPolicyError() {
		assertThrows(PricingPolicyException.class,
				() -> PricingStrategyFactory.fromProperties(props("tax.type", "none"))); // discount.type missing
		assertThrows(PricingPolicyException.class,
				() -> PricingStrategyFactory.fromProperties(props("discount.type", "magic", "tax.type", "none"))); // unknown
																													// type
		assertThrows(PricingPolicyException.class,
				() -> PricingStrategyFactory.fromProperties(props("discount.type", "percentage", "tax.type", "none"))); // rate
																														// missing
		assertThrows(PricingPolicyException.class, () -> PricingStrategyFactory
				.fromProperties(props("discount.type", "percentage", "discount.rate", "abc", "tax.type", "none")));
		assertThrows(PricingPolicyException.class, () -> PricingStrategyFactory
				.fromProperties(props("discount.type", "none", "tax.type", "percentage", "tax.rate", "2"))); // out of
																												// range
	}

	@Test
	void bundledPolicyFileLoads() {
		PricingStrategy s = PricingStrategyFactory.fromResource("pricing.properties");
		assertNotNull(s.calculate(SIXTY));
	}

	@Test
	void missingPolicyFileIsReportedAndUnavailableStrategyNeverInventsAmounts() {
		assertThrows(PricingPolicyException.class,
				() -> PricingStrategyFactory.fromResource("does-not-exist.properties"));
		PricingStrategy unavailable = PricingStrategyFactory.unavailable("test");
		assertThrows(PricingPolicyException.class, () -> unavailable.calculate(SIXTY));
	}
}
