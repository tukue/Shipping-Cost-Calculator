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
            "DOMESTIC, STANDARD, true, false",
            "DOMESTIC, EXPRESS, false, false",
            "INTERNATIONAL, STANDARD, false, false",
            "INTERNATIONAL, EXPRESS, false, true"
    })
    void supportsOnlyItsDestinationAndSpeed(Destination destination, Speed speed,
                                           boolean domesticSupported,
                                           boolean internationalSupported) {
        var request = new ShippingRequest(destination, speed, 10.0);

        assertEquals(domesticSupported, new StandardDomesticShipping().supports(request));
        assertEquals(internationalSupported, new ExpressInternationalShipping().supports(request));
    }
}
