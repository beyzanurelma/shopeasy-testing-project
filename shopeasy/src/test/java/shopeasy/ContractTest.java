package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ContractTest {

    private ShoppingCart cart;
    private PriceCalculator calculator;
    private Product product;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCart();
        calculator = new PriceCalculator();
        product = new Product("P001", "Widget", 10.0, 50);
    }

    // ---------------------------
    // SHOPPING CART CONTRACTS
    // ---------------------------

    @Test
    void addItem_validInput_shouldNotThrow() {
        assertThatCode(() ->
                cart.addItem(product, 3)
        ).doesNotThrowAnyException();
    }

    @Test
    void addItem_nullProduct_shouldThrowAssertionError() {
        assertThatThrownBy(() ->
                cart.addItem(null, 1)
        ).isInstanceOf(AssertionError.class);
    }

    @Test
    void addItem_negativeQuantity_shouldThrowAssertionError() {
        assertThatThrownBy(() ->
                cart.addItem(product, 0)
        ).isInstanceOf(AssertionError.class);
    }

    @Test
    void applyDiscount_validRate_shouldWork() {
        cart.addItem(product, 2);

        assertThatCode(() ->
                cart.applyDiscount(10)
        ).doesNotThrowAnyException();
    }

    @Test
    void applyDiscount_invalidRate_shouldThrowAssertionError() {
        assertThatThrownBy(() ->
                cart.applyDiscount(150)
        ).isInstanceOf(AssertionError.class);
    }

    // ---------------------------
    // PRICE CALCULATOR CONTRACTS
    // ---------------------------

    @Test
    void calculate_validInput_shouldNotThrow() {
        assertThatCode(() ->
                calculator.calculate(100, 10, 20)
        ).doesNotThrowAnyException();
    }

    @Test
    void calculate_negativeBasePrice_shouldThrowAssertionError() {
        assertThatThrownBy(() ->
                calculator.calculate(-5, 10, 10)
        ).isInstanceOf(AssertionError.class);
    }

    @Test
    void calculate_invalidDiscount_shouldThrowAssertionError() {
        assertThatThrownBy(() ->
                calculator.calculate(100, 120, 10)
        ).isInstanceOf(AssertionError.class);
    }

    @Test
    void calculate_invalidTax_shouldThrowAssertionError() {
        assertThatThrownBy(() ->
                calculator.calculate(100, 10, -5)
        ).isInstanceOf(AssertionError.class);
    }
}
