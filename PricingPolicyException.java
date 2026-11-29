package pealmart.pricing;

/**
 * Signals that the discount/tax policy is missing, invalid or cannot be evaluated
 * (UC15 alternative 2a, UC16 alternative 2a). The system reports this instead of inventing amounts.
 */
public class PricingPolicyException extends IllegalStateException {
    public PricingPolicyException(String message) { super(message); }
    public PricingPolicyException(String message, Throwable cause) { super(message, cause); }
}
