# ShopEasy Testing Project Report

## Student Information

- Course: Software Testing
- Project: ShopEasy Testing Project
- Language: Java
- Build Tool: Maven
- IDE: Visual Studio Code

---

# 1. Project Overview

This project applies different software testing techniques to the ShopEasy e-commerce system.

The following topics were implemented:

- Unit Testing
- Structural Testing
- Design by Contract
- Property-Based Testing
- Mocking & Stubbing
- Code Coverage Analysis
- Mutation Testing (Bonus)

Technologies used:

- JUnit 5
- AssertJ
- jqwik
- Mockito
- JaCoCo
- PIT Mutation Testing

---

# 2. Task 1 – Unit Testing

Unit tests were written for the main components of the system.

Tested features include:

- Shopping cart operations
- Product creation
- Quantity updates
- Discount calculations
- Price calculations
- Exception handling

JUnit 5 and AssertJ were used to create readable and maintainable tests.

---

# 3. Task 2 – Structural Testing & Coverage

JaCoCo was used to measure test coverage.

## JaCoCo Results

| Metric | Result |
|---|---|
| Instruction Coverage | 75% |
| Branch Coverage | 70% |
| Lines Missed | 14 / 133 |
| Methods Missed | 8 / 37 |
| Classes Missed | 0 / 6 |

The report was generated using:

```bash
mvn test
```

# 4. Task 3 – Design by Contract

Java assertions were used to implement Design by Contract principles.

Assertions were added for:

- Preconditions  
- Postconditions  
- Invariants  

## Examples

- Product must not be null  
- Quantity must be greater than zero  
- Discount rate must be between 0 and 100  
- Cart total must never become negative  

Contract tests were written to verify both valid and invalid behaviors.

---

# 5. Task 4 – Property-Based Testing

Property-based testing was implemented using jqwik.

Randomized inputs were automatically generated to test many scenarios.

## Implemented Properties

- Final price should never be negative  
- Zero discount and zero tax should return base price  
- Increasing discount should not increase final price  
- Cart total should be independent of insertion order  

During testing, jqwik discovered an edge case involving duplicate product IDs.

This demonstrated the usefulness of property-based testing for detecting hidden bugs.

---

# 6. Task 5 – Mocking & Stubbing

Mockito was used to isolate `OrderProcessor` from external dependencies.

## Mocked Components

- InventoryService  
- PaymentGateway  

## Tested Scenarios

- Successful checkout  
- Inventory failure  
- Payment failure  
- Partial availability  

Mockito verification was also used:

```java
verify(paymentGateway, never()).charge(anyString(), anyDouble());
```

## 7. Mutation Testing (Bonus)

PIT mutation testing was executed successfully.

Mutation testing evaluates test quality by introducing small changes (mutants) into the code.

### PIT Results

| Metric              | Result |
|--------------------|--------|
| Number of Classes  | 6      |
| Line Coverage      | 87%    |
| Mutation Coverage  | 76%    |
| Test Strength      | 88%    |

**Command used:**

```bash
mvn org.pitest:pitest-maven:mutationCoverage
```

## 8. Problems Encountered

Some issues encountered during development:

- Locale formatting produced `3,00` instead of `3.00`
- jqwik generated duplicate product IDs
- PIT failed because of incorrect `argLine` configuration

All issues were investigated and fixed successfully.

---

## 9. Conclusion

This project improved understanding of modern software testing techniques in Java.

The project demonstrated:

- Unit testing
- Structural testing
- Property-based testing
- Mocking
- Code coverage analysis
- Mutation testing

Using multiple testing approaches together increased confidence in the reliability and correctness of the ShopEasy system.