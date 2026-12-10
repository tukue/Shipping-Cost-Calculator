package se.lexicon.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import se.lexicon.calculator.ExpressDomesticShipping;
import se.lexicon.calculator.ExpressInternationalShipping;
import se.lexicon.calculator.StandardDomesticShipping;
import se.lexicon.calculator.StandardInternationalShipping;
import se.lexicon.model.Destination;
import se.lexicon.model.ShippingRequest;
import se.lexicon.model.Speed;
import se.lexicon.service.ShippingCalculatorFactory;
import se.lexicon.service.ShippingCostCalculator;
import se.lexicon.service.ShippingService;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppConfigTest {
    @Test
    void injectsAllManagedCalculatorsIntoFactory() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            var factory = context.getBean(ShippingCalculatorFactory.class);

            assertEquals(4, context.getBeansOfType(ShippingCostCalculator.class).size());
            assertSame(context.getBean(StandardDomesticShipping.class),
                    factory.getCalculator(new ShippingRequest(Destination.DOMESTIC, Speed.STANDARD, 10.0)));
            assertSame(context.getBean(ExpressDomesticShipping.class),
                    factory.getCalculator(new ShippingRequest(Destination.DOMESTIC, Speed.EXPRESS, 10.0)));
            assertSame(context.getBean(StandardInternationalShipping.class),
                    factory.getCalculator(new ShippingRequest(Destination.INTERNATIONAL, Speed.STANDARD, 15.0)));
            assertSame(context.getBean(ExpressInternationalShipping.class),
                    factory.getCalculator(new ShippingRequest(Destination.INTERNATIONAL, Speed.EXPRESS, 15.0)));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "default, DOMESTIC, STANDARD, 17.0",
            "default, DOMESTIC, EXPRESS, 30.0",
            "default, INTERNATIONAL, STANDARD, 45.0",
            "default, INTERNATIONAL, EXPRESS, 70.0",
            "test, DOMESTIC, STANDARD, 17.0",
            "dev, DOMESTIC, STANDARD, 11.0",
            "dev, DOMESTIC, EXPRESS, 21.0",
            "dev, INTERNATIONAL, STANDARD, 30.0",
            "dev, INTERNATIONAL, EXPRESS, 55.0",
            "prod, DOMESTIC, STANDARD, 17.0",
            "prod, DOMESTIC, EXPRESS, 30.0",
            "prod, INTERNATIONAL, STANDARD, 45.0",
            "prod, INTERNATIONAL, EXPRESS, 70.0"
    })
    void injectsPricesForTheSelectedProfile(String profile, Destination destination,
                                           Speed speed, double expectedCost) {
        try (var context = new AnnotationConfigApplicationContext()) {
            if (!profile.equals("default")) {
                context.getEnvironment().setActiveProfiles(profile);
            }
            context.register(AppConfig.class);
            context.refresh();

            var service = context.getBean(ShippingService.class);
            assertEquals(expectedCost, service.quote(
                    new ShippingRequest(destination, speed, 10.0)), 0.000001);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "dev, true, 11.0",
            "dev, false, 11.0",
            "prod, true, 17.0",
            "prod, false, 17.0"
    })
    void profilePricesDoNotDependOnConfigurationRegistrationOrder(
            String profile, boolean pricingConfigFirst, double expectedCost) {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles(profile);
            Class<?> pricingConfig = profile.equals("dev")
                    ? DevelopmentPricingConfig.class : ProductionPricingConfig.class;
            if (pricingConfigFirst) {
                context.register(pricingConfig, AppConfig.class);
            } else {
                context.register(AppConfig.class, pricingConfig);
            }
            context.refresh();

            var service = context.getBean(ShippingService.class);
            assertEquals(expectedCost, service.quote(
                    new ShippingRequest(Destination.DOMESTIC, Speed.STANDARD, 10.0)), 0.000001);
        }
    }

    @ParameterizedTest
    @CsvSource({"DOMESTIC, EXPRESS", "INTERNATIONAL, STANDARD", "INTERNATIONAL, EXPRESS"})
    void injectedServiceRejectsRequestsWithoutAMatchingCalculator(Destination destination, Speed speed) {
        try (var context = new AnnotationConfigApplicationContext(
                DefaultPricingConfig.class, StandardDomesticShipping.class,
                ShippingCalculatorFactory.class, ShippingService.class)) {
            var service = context.getBean(ShippingService.class);
            assertEquals(17.0, service.quote(
                    new ShippingRequest(Destination.DOMESTIC, Speed.STANDARD, 10.0)), 0.000001);
            var request = new ShippingRequest(destination, speed, 10.0);

            var exception = assertThrows(IllegalArgumentException.class, () -> service.quote(request));

            assertEquals("No calculator for request: " + request, exception.getMessage());
        }
    }

    @Test
    void externalPricesOverrideProfileAndDefaultValues() {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles("dev");
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource(
                    "testPrices", Map.of(
                            "shipping.domestic.standard.base-cost", "7",
                            "shipping.domestic.standard.cost-per-kg", "2")));
            context.register(AppConfig.class);
            context.refresh();

            var service = context.getBean(ShippingService.class);
            assertEquals(27.0, service.quote(
                    new ShippingRequest(Destination.DOMESTIC, Speed.STANDARD, 10.0)), 0.000001);
            assertEquals(55.0, service.quote(
                    new ShippingRequest(Destination.INTERNATIONAL, Speed.EXPRESS, 10.0)), 0.000001);
        }
    }
}
