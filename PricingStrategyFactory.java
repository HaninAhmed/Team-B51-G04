package pealmart.pricing;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;

/**
 * Factory pattern (creational): builds the {@link PricingStrategy} from the store's pricing policy
 * (pricing.properties) so the policy is configurable and not hard-coded.
 * Missing or invalid policy data raises {@link PricingPolicyException} (UC16 alternative 2a).
 *
 * To add a new rule type: write one new rule class and add ONE line to the registry below.
 */
public final class PricingStrategyFactory {
    private static final Map<String, Function<Properties, DiscountRule>> DISCOUNT_TYPES = new LinkedHashMap<>();
    private static final Map<String, Function<Properties, TaxRule>> TAX_TYPES = new LinkedHashMap<>();
    static {
        DISCOUNT_TYPES.put("none", p -> new PercentageDiscountRule(BigDecimal.ZERO));
        DISCOUNT_TYPES.put("percentage", p -> new PercentageDiscountRule(decimal(p, "discount.rate")));
        DISCOUNT_TYPES.put("threshold", p -> new ThresholdDiscountRule(decimal(p, "discount.minSubtotal"), decimal(p, "discount.rate")));
        TAX_TYPES.put("none", p -> new PercentageTaxRule(BigDecimal.ZERO));
        TAX_TYPES.put("percentage", p -> new PercentageTaxRule(decimal(p, "tax.rate")));
    }
    private PricingStrategyFactory() { }

    /** Creates the strategy from policy properties. */
    public static PricingStrategy fromProperties(Properties p) {
        DiscountRule discount = build(DISCOUNT_TYPES, p, "discount.type", "discount");
        TaxRule tax = build(TAX_TYPES, p, "tax.type", "tax");
        return new RuleBasedPricingStrategy(List.of(discount), List.of(tax));
    }

    /** Loads the policy from a classpath resource such as "pricing.properties". */
    public static PricingStrategy fromResource(String resourceName) {
        try (InputStream in = PricingStrategyFactory.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (in == null) throw new PricingPolicyException("Pricing policy file not found: " + resourceName);
            Properties p = new Properties();
            p.load(in);
            return fromProperties(p);
        } catch (IOException e) {
            throw new PricingPolicyException("Pricing policy file could not be read: " + resourceName, e);
        }
    }

    /** A strategy that always reports the policy problem, so a sale can never be finalized with invented amounts. */
    public static PricingStrategy unavailable(String reason) {
        return lines -> { throw new PricingPolicyException("Pricing policy is missing or invalid: " + reason); };
    }

    private static <R> R build(Map<String, Function<Properties, R>> registry, Properties p, String typeKey, String label) {
        String type = text(p, typeKey).toLowerCase(Locale.ROOT);
        Function<Properties, R> builder = registry.get(type);
        if (builder == null) throw new PricingPolicyException("Unknown " + typeKey + " '" + type + "'. Allowed: " + registry.keySet());
        try { return builder.apply(p); }
        catch (PricingPolicyException e) { throw e; }
        catch (IllegalArgumentException e) { throw new PricingPolicyException("Invalid " + label + " policy: " + e.getMessage(), e); }
    }

    private static String text(Properties p, String key) {
        String v = p == null ? null : p.getProperty(key);
        if (v == null || v.isBlank()) throw new PricingPolicyException("Pricing policy value is missing: " + key);
        return v.trim();
    }

    private static BigDecimal decimal(Properties p, String key) {
        String v = text(p, key);
        try { return new BigDecimal(v); }
        catch (NumberFormatException e) { throw new PricingPolicyException("Pricing policy value is not a number: " + key + "=" + v, e); }
    }
}
