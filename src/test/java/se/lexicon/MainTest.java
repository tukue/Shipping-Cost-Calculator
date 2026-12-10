package se.lexicon;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {
    @Test
    void springApplicationPrintsTheOriginalQuotes() {
        var output = new ByteArrayOutputStream();
        var originalOut = System.out;

        try (var capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(capturedOut);
            Main.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        assertEquals(List.of(
                "Shipping cost: 17.0",
                "Shipping cost: 92.5",
                "Shipping cost: 11.0",
                "Shipping cost: 115.0"
        ), output.toString(StandardCharsets.UTF_8).lines().toList());
    }
}
