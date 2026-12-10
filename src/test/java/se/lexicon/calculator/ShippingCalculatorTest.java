package se.lexicon.calculator;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import se.lexicon.model.Destination;
import se.lexicon.model.ShippingRequest;
import se.lexicon.model.Speed;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShippingCalculatorTest {
    @ParameterizedTest
    @CsvSource({
            "DOMESTIC, STANDARD, true, false, false, false",
            "DOMESTIC, EXPRESS, false, true, false, false",
            "INTERNATIONAL, STANDARD, false, false, true, false",
            "INTERNATIONAL, EXPRESS, false, false, false, true"
    })
    void supportsOnlyItsDestinationAndSpeed(Destination destination, Speed speed,
                                           boolean domesticStandardSupported,
                                           boolean domesticExpressSupported,
                                           boolean internationalStandardSupported,
                                           boolean internationalExpressSupported) {
        var request = new ShippingRequest(destination, speed, 10.0);

        assertEquals(domesticStandardSupported, new StandardDomesticShipping(5, 1.2).supports(request));
        assertEquals(domesticExpressSupported, new ExpressDomesticShipping(10, 2).supports(request));
        assertEquals(internationalStandardSupported, new StandardInternationalShipping(15, 3).supports(request));
        assertEquals(internationalExpressSupported, new ExpressInternationalShipping(25, 4.5).supports(request));
    }
}
