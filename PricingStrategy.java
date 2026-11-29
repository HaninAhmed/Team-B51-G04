package pealmart.pricing;
import pealmart.domain.SaleLine;
import java.util.List;
/** Strategy pattern (behavioral): pricing rules can be replaced without changing sale processing. */
public interface PricingStrategy { PricingResult calculate(List<SaleLine> lines); }
