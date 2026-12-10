package se.lexicon.calculator;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import se.lexicon.model.Destination;
import se.lexicon.model.ShippingRequest;
import se.lexicon.model.Speed;
import se.lexicon.service.ShippingCostCalculator;

@Component
public class ExpressInternationalShipping implements ShippingCostCalculator {
    private final double baseCost;
    private final double costPerKg;

    public ExpressInternationalShipping(
            @Value("${shipping.international.express.base-cost}") double baseCost,
            @Value("${shipping.international.express.cost-per-kg}") double costPerKg) {
        this.baseCost = baseCost;
        this.costPerKg = costPerKg;
    }

    @PostConstruct
    public void logCreation() {
        System.out.println("Created shipping calculator: ExpressInternationalShipping");
    }

    @Override
    public boolean supports(ShippingRequest r) {
        return r.destination() == Destination.INTERNATIONAL && r.speed() == Speed.EXPRESS;
    }

    @Override
    public double calculate(ShippingRequest r) {
        return baseCost + costPerKg * r.weightKg();
    }
}
