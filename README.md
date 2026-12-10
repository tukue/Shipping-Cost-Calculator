![Lexicon Logo](https://lexicongruppen.se/media/wi5hphtd/lexicon-logo.svg)

# Workshop: Shipping Cost Calculator

The **Shipping Cost Calculator** is a small console-based Java application that calculates the cost of shipping an order
based on a few simple inputs.

The goal of the application is to determine **how much shipping should cost** depending on **how and where** a package
is being shipped.

---

## 🔗 Repository

Fork the repository to get started:

> **Note:** Make sure to fork the repository to your own GitHub account before cloning it locally.

---

## 🚚 What Does the Application Do?

The application receives a **shipping request** that contains:

- **Destination**
    - `DOMESTIC`
    - `INTERNATIONAL`

- **Shipping Speed**
    - `STANDARD`
    - `EXPRESS`

- **Package Weight**
    - Weight in kilograms

Based on this information, the application selects the **correct shipping strategy** and calculates the final shipping
cost.

---

## How the Logic Is Structured

The application is designed using **interfaces and multiple implementations**:

- A common interface:
    - `ShippingCostCalculator`

- Multiple implementations of that interface, each responsible for a specific case:
    - Standard Domestic Shipping
    - Express Domestic Shipping
    - Standard International Shipping
    - Express International Shipping

Each implementation knows:

- **Which type of request it supports**
- **How to calculate the cost for that request**

This design allows the application to:

- Support multiple shipping rules
- Be extended easily without rewriting existing logic

---

## Supporting Components

To coordinate the calculation process, the application uses:

- **A factory**
    - Selects the correct `ShippingCostCalculator` based on the request

- **A service**
    - Uses the factory to calculate and return the shipping cost

- **A main entry point**
    - Starts the Spring application context
    - Retrieves the shipping service
    - Runs the sample requests and closes the context

Spring now creates the calculators, factory, and service. Shipping requests remain plain Java records.

---

## Your Task

Your task is to **refactor this application using the Spring Framework**.

The starter application was written using **pure Java**, where:

- Objects are created manually using `new`
- Dependencies are wired together in the `main` method

You will replace this manual wiring by using **Spring Core features**.

Refactor the application so that:

- Object creation is handled by the **Spring IoC Container**
- Dependencies are injected using **Spring Dependency Injection (DI)**
- The application logic remains the same, but **Spring manages the object graph**

1. Configure the Spring Container
2. Register Application Classes as Spring Beans
3. Use Constructor-Based Dependency Injection
4. Transfer Object Creation to the IoC Container

---

## Optional Tasks (Implemented)

1. **Add More Shipping Strategies**
    - Domestic Express
    - International Standard

2. **Log Bean Creation**
    - Add `@PostConstruct` to each shipping calculator
    - Print a message when the bean is created

3. **Use `application.properties`**
    - Move pricing values (base cost, cost per kg) to properties
    - Inject them into calculators

4. **Use Spring Profiles**
    - Create `dev` and `prod` profiles
    - Use different prices per profile

---

## Running the Application

Run `se.lexicon.Main` from your IDE with JDK 25 and the Maven dependencies loaded.
At startup, each calculator prints one bean creation message. The six sample
requests print shipping costs of `17.0`, `92.5`, `11.0`, `115.0`, `30.0`, and
`60.0` using default or production prices.

`AppConfig` enables component scanning. Spring registers all four calculators and the
factory as components, and `ShippingService` as a service. The existing single
constructors inject all calculators into the factory and the factory into the
service. `Main` retrieves the service from the context and closes the context
using try-with-resources. Each calculator receives its base cost and per-kg rate
through constructor parameters annotated with `@Value`. Its `@PostConstruct`
method logs creation after dependency injection.

## Pricing and Profiles

The formula for every strategy is `base cost + cost per kg × weight in kg`.
The following workshop rates are configurable:

| Strategy | Default / prod base cost | Default / prod per kg | Dev base cost | Dev per kg |
| --- | ---: | ---: | ---: | ---: |
| Domestic Standard | 5 | 1.2 | 3 | 0.8 |
| Domestic Express | 10 | 2.0 | 6 | 1.5 |
| International Standard | 15 | 3.0 | 10 | 2.0 |
| International Express | 25 | 4.5 | 20 | 3.5 |

- `src/main/resources/application.properties` supplies all default prices.
- `application-dev.properties` supplies development overrides.
- `application-prod.properties` explicitly sets the production prices, matching the defaults.

Select one profile at a time by adding `-Dspring.profiles.active=dev` or
`-Dspring.profiles.active=prod` to your IDE's Java VM options. With no active
profile, the default prices apply. The dev sample requests print `11.0`, `72.5`,
`7.0`, `90.0`, `21.0`, and `40.0`.

This is a Spring Core application: `AppConfig` discovers the pricing configuration
classes. Each profile-specific configuration uses `@PropertySource` to load
`application.properties` first and its override file second, so the profile prices
win regardless of configuration registration order. `DefaultPricingConfig` loads
only the default prices when neither `dev` nor `prod` is active, including when
other unrelated profiles are selected.

Individual prices can also be overridden with Java system properties. For
example, `-Dshipping.domestic.standard.base-cost=7` overrides the base cost in
both the default and profile-specific files.

## Running Tests

With JDK 25 and Maven installed, run:

```sh
mvn --batch-mode --no-transfer-progress verify
```

GitHub Actions runs this build on every push and pull request. You can also run it
manually from the Actions tab. Tests cover strategy selection, shipping prices
(including zero and fractional weights), rejection by a Spring-wired service with
a partial calculator registry, constructor injection, default/dev/prod prices,
configuration registration order, external price overrides, bean lifecycle logging,
and the console entry point.
