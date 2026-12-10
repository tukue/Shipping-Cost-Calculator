package se.lexicon.service;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import se.lexicon.calculator.ExpressInternationalShipping;
import se.lexicon.calculator.StandardDomesticShipping;
import se.lexicon.model.Destination;
import se.lexicon.model.ShippingRequest;
import se.lexicon.model.Speed;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShippingServiceTest {
    private final ShippingService service = new ShippingService(
            new ShippingCalculatorFactory(List.of(
                    new StandardDomesticShipping(),
                    new ExpressInternationalShipping()
            ))
    );

    @ParameterizedTest
    @CsvSource({
            "DOMESTIC, STANDARD, 10.0, 17.0",
            "DOMESTIC, STANDARD, 5.0, 11.0",
            "DOMESTIC, STANDARD, 0.0, 5.0",
            "DOMESTIC, STANDARD, 2.5, 8.0",
            "INTERNATIONAL, EXPRESS, 15.0, 92.5",
            "INTERNATIONAL, EXPRESS, 20.0, 115.0",
            "INTERNATIONAL, EXPRESS, 0.0, 25.0",
            "INTERNATIONAL, EXPRESS, 2.5, 36.25"
    })
    void quotesSupportedRequests(Destination destination, Speed speed,
                                 double weightKg, double expectedCost) {
        var request = new ShippingRequest(destination, speed, weightKg);

        assertEquals(expectedCost, service.quote(request), 0.000001);
    }

    @ParameterizedTest
    @CsvSource({"DOMESTIC, EXPRESS", "INTERNATIONAL, STANDARD"})
    void rejectsUnsupportedRequests(Destination destination, Speed speed) {
        var request = new ShippingRequest(destination, speed, 10.0);

        var exception = assertThrows(IllegalArgumentException.class,
                () -> service.quote(request));

        assertEquals("No calculator for request: " + request, exception.getMessage());
    }
}
