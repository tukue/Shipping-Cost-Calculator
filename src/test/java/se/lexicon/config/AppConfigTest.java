package se.lexicon.config;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import se.lexicon.calculator.ExpressInternationalShipping;
import se.lexicon.calculator.StandardDomesticShipping;
import se.lexicon.model.Destination;
import se.lexicon.model.ShippingRequest;
import se.lexicon.model.Speed;
import se.lexicon.service.ShippingCalculatorFactory;
import se.lexicon.service.ShippingService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppConfigTest {
    @Test
    void injectsManagedCalculatorsIntoFactory() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            var factory = context.getBean(ShippingCalculatorFactory.class);

            assertSame(context.getBean(StandardDomesticShipping.class),
                    factory.getCalculator(new ShippingRequest(Destination.DOMESTIC, Speed.STANDARD, 10.0)));
            assertSame(context.getBean(ExpressInternationalShipping.class),
                    factory.getCalculator(new ShippingRequest(Destination.INTERNATIONAL, Speed.EXPRESS, 15.0)));
        }
    }

    @Test
    void injectedServiceQuotesBothSupportedStrategies() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            var service = context.getBean(ShippingService.class);

            assertEquals(17.0, service.quote(
                    new ShippingRequest(Destination.DOMESTIC, Speed.STANDARD, 10.0)), 0.000001);
            assertEquals(92.5, service.quote(
                    new ShippingRequest(Destination.INTERNATIONAL, Speed.EXPRESS, 15.0)), 0.000001);
        }
    }

    @Test
    void injectedServiceStillRejectsUnsupportedStrategies() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            var service = context.getBean(ShippingService.class);

            assertThrows(IllegalArgumentException.class, () -> service.quote(
                    new ShippingRequest(Destination.DOMESTIC, Speed.EXPRESS, 10.0)));
            assertThrows(IllegalArgumentException.class, () -> service.quote(
                    new ShippingRequest(Destination.INTERNATIONAL, Speed.STANDARD, 10.0)));
        }
    }
}
