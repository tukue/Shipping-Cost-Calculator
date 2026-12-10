package se.lexicon.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;

@Configuration
@Profile("!dev & !prod")
@PropertySource("classpath:application.properties")
public class DefaultPricingConfig {
}
