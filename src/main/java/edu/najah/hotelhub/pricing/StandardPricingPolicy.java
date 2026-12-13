package edu.najah.hotelhub.pricing;

import java.math.BigDecimal;
import java.util.List;

/** «ConcreteStrategy»: applies its adjustments in order, each multiplying the running amount. */
public class StandardPricingPolicy implements PricingPolicy {

    private final List<PriceAdjustment> adjustments;

    public StandardPricingPolicy(List<PriceAdjustment> adjustments) {
        this.adjustments = List.copyOf(adjustments);
    }

    @Override
    public String name() {
        return "Standard";
    }

    @Override
    public BigDecimal apply(BigDecimal subtotal, PricingContext context) {
        BigDecimal running = subtotal;
        for (PriceAdjustment adjustment : adjustments) {
            running = running.multiply(adjustment.factor(context));
        }
        return running;
    }
}
