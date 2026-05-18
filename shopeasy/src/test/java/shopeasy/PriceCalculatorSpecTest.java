package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 1 – Specification-Based Testing (Chapter 2)
 *
 * <p>Target class: {@link PriceCalculator}
 *
 * <p>Your goal is to test {@code PriceCalculator.calculate(basePrice, discountRate, taxRate)}
 * using the domain testing technique from Chapter 2:
 * <ol>
 *   <li>Identify equivalence partitions for each input dimension.</li>
 *   <li>Identify boundary values between partitions (on-point / off-point).</li>
 *   <li>Write at least 10 meaningful test cases that cover both partitions and boundaries.</li>
 *   <li>Use {@code @ParameterizedTest} with {@code @CsvSource} for tests that share structure.</li>
 *   <li>Add a comment above each test method explaining which partition or boundary it covers.</li>
 * </ol>
 *
 * <h3>Input dimensions to consider</h3>
 * <ul>
 *   <li><b>basePrice</b> – zero, positive, very large</li>
 *   <li><b>discountRate</b> – 0 (no discount), (0,100) typical, 100 (full discount)</li>
 *   <li><b>taxRate</b> – 0 (no tax), (0,100) typical, 100 (100% tax)</li>
 * </ul>
 */
class PriceCalculatorSpecTest {

    private PriceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PriceCalculator();
    }

    /** Partition: typical valid inputs — verifies normal formula calculation */
    @ParameterizedTest(name = "base={0}, disc={1}%, tax={2}% => {3}")
    @CsvSource({
            "100.0, 20.0, 10.0, 88.0",
            "200.0, 25.0, 20.0, 180.0",
            "50.0, 10.0, 5.0, 47.25"
    })
    void typicalValues(double base,
                       double disc,
                       double tax,
                       double expected) {

        assertThat(calculator.calculate(base, disc, tax))
                .isCloseTo(expected, within(0.001));
    }

    /** Boundary: basePrice at lower bound (0) — result should always be 0 */
    @ParameterizedTest
    @CsvSource({
            "0.0, 0.0, 0.0",
            "0.0, 20.0, 10.0",
            "0.0, 100.0, 100.0"
    })
    void zeroBasePriceAlwaysReturnsZero(double base,
                                        double disc,
                                        double tax) {

        assertThat(calculator.calculate(base, disc, tax))
                .isEqualTo(0.0);
    }

    /** Boundary: discountRate at lower bound (0%) — no discount applied */
    @ParameterizedTest
    @CsvSource({
            "100.0, 0.0, 10.0, 110.0",
            "250.0, 0.0, 20.0, 300.0"
    })
    void zeroDiscountMeansNoReduction(double base,
                                      double disc,
                                      double tax,
                                      double expected) {

        assertThat(calculator.calculate(base, disc, tax))
                .isCloseTo(expected, within(0.001));
    }

    /** Boundary: taxRate at lower bound (0%) — no tax applied */
    @ParameterizedTest
    @CsvSource({
            "100.0, 20.0, 0.0, 80.0",
            "300.0, 50.0, 0.0, 150.0"
    })
    void zeroTaxMeansNoTaxApplied(double base,
                                  double disc,
                                  double tax,
                                  double expected) {

        assertThat(calculator.calculate(base, disc, tax))
                .isCloseTo(expected, within(0.001));
    }

    /** Boundary: discountRate at upper bound (100%) — final price becomes 0 */
    @ParameterizedTest
    @CsvSource({
            "100.0, 100.0, 0.0",
            "500.0, 100.0, 10.0"
    })
    void fullDiscountAlwaysReturnsZero(double base,
                                       double disc,
                                       double tax) {

        assertThat(calculator.calculate(base, disc, tax))
                .isEqualTo(0.0);
    }

    /** Boundary: taxRate at upper bound (100%) — price doubles after tax */
    @ParameterizedTest
    @CsvSource({
            "100.0, 0.0, 100.0, 200.0",
            "50.0, 20.0, 100.0, 80.0"
    })
    void hundredPercentTaxDoublesDiscountedPrice(double base,
                                                 double disc,
                                                 double tax,
                                                 double expected) {

        assertThat(calculator.calculate(base, disc, tax))
                .isCloseTo(expected, within(0.001));
    }

    /** Partition: very large base price — calculation should still be correct */
    @Test
    void largeBasePriceShouldBeCalculatedCorrectly() {

        double result = calculator.calculate(1_000_000, 10, 20);

        assertThat(result)
                .isCloseTo(1_080_000, within(0.001));
    }
}