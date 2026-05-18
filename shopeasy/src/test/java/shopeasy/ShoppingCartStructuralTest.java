package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 2 – Structural Testing & Code Coverage (Chapter 3)
 *
 * <p>Target class: {@link ShoppingCart}
 *
 * <h3>Workflow</h3>
 * <ol>
 *   <li>Write an initial test suite based on the specification (Javadoc of ShoppingCart).</li>
 *   <li>Run {@code mvn test} to generate the JaCoCo report:
 *       <pre>  target/site/jacoco/index.html</pre></li>
 *   <li>Open the report, navigate to {@code ShoppingCart}, and identify uncovered branches.</li>
 *   <li>Add tests specifically to cover those branches until branch coverage >= 80%.</li>
 *   <li>Take a screenshot of the final JaCoCo summary and put it in {@code report/jacoco-screenshot.png}.</li>
 * </ol>
 *
 * <h3>Branches to think about</h3>
 * <ul>
 *   <li>{@code addItem}: product already in cart vs. new product</li>
 *   <li>{@code removeItem}: product found vs. not found in cart</li>
 *   <li>{@code updateQuantity}: product found vs. not found, quantity valid vs. invalid</li>
 *   <li>{@code applyDiscount}: zero discount, positive discount</li>
 *   <li>{@code total}: empty cart vs. non-empty cart</li>
 * </ul>
 *
 * <h3>Bonus (PIT Mutation Testing)</h3>
 * Run: {@code mvn org.pitest:pitest-maven:mutationCoverage}
 * <br>Examine the HTML report in {@code target/pit-reports/}. Find two surviving mutants,
 * explain why each survived, and describe a test that would kill it. Add this analysis
 * to your reflection report.
 */
class ShoppingCartStructuralTest {

    private ShoppingCart cart;
    private Product apple;
    private Product banana;

    @BeforeEach
    void setUp() {
        cart   = new ShoppingCart();
        apple  = new Product("P001", "Apple", 1.50, 100);
        banana = new Product("P002", "Banana", 0.80, 50);
    }

    /** Branch: adding a new product to an empty cart */
    @Test
    void addNewProductShouldIncreaseItemCount() {

        cart.addItem(apple, 2);

        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.total()).isEqualTo(3.0);
    }

    /** Branch: adding the same product again should merge quantities */
    @Test
    void addingExistingProductShouldCombineQuantities() {

        cart.addItem(apple, 2);
        cart.addItem(apple, 3);

        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(5);
    }

    /** Branch: removing an existing product */
    @Test
    void removeExistingProductShouldDeleteItem() {

        cart.addItem(apple, 2);

        cart.removeItem("P001");

        assertThat(cart.itemCount()).isEqualTo(0);
        assertThat(cart.total()).isEqualTo(0.0);
    }

    /** Branch: removing a product that does not exist */
    @Test
    void removingNonExistingProductShouldDoNothing() {

        cart.addItem(apple, 2);

        cart.removeItem("UNKNOWN");

        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.total()).isEqualTo(3.0);
    }

    /** Branch: valid quantity update */
    @Test
    void updateQuantityShouldChangeQuantityCorrectly() {

        cart.addItem(apple, 2);

        cart.updateQuantity("P001", 5);

        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(5);
        assertThat(cart.total()).isEqualTo(7.5);
    }

    /** Branch: invalid quantity (0) should throw exception */
    @Test
    void updateQuantityWithZeroShouldThrowException() {

        cart.addItem(apple, 1);

        assertThatThrownBy(() ->
                cart.updateQuantity("P001", 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Quantity must be > 0");
    }

    /** Branch: invalid quantity (negative) should throw exception */
    @Test
    void updateQuantityWithNegativeValueShouldThrowException() {

        cart.addItem(apple, 1);

        assertThatThrownBy(() ->
                cart.updateQuantity("P001", -5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Quantity must be > 0");
    }

    /** Branch: updating a non-existing product */
    @Test
    void updatingMissingProductShouldThrowException() {

        assertThatThrownBy(() ->
                cart.updateQuantity("UNKNOWN", 3))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found");
    }

    /** Branch: zero discount should not change total */
    @Test
    void zeroDiscountShouldKeepOriginalTotal() {

        cart.addItem(apple, 2);

        double discounted = cart.applyDiscount(0);

        assertThat(discounted).isEqualTo(3.0);
    }

    /** Branch: positive discount should reduce total */
    @Test
    void positiveDiscountShouldReduceTotal() {

        cart.addItem(apple, 2);

        double discounted = cart.applyDiscount(20);

        assertThat(discounted).isEqualTo(2.4);
    }

    /** Branch: total calculation with multiple products */
    @Test
    void totalShouldSumMultipleProductsCorrectly() {

        cart.addItem(apple, 2);
        cart.addItem(banana, 5);

        assertThat(cart.total()).isEqualTo(7.0);
    }

    /** Branch: total on empty cart */
    @Test
    void emptyCartShouldHaveZeroTotal() {

        assertThat(cart.total()).isEqualTo(0.0);
        assertThat(cart.itemCount()).isEqualTo(0);
    }

    /** Branch: clear should remove all products */
    @Test
    void clearShouldEmptyTheCart() {

        cart.addItem(apple, 2);
        cart.addItem(banana, 3);

        cart.clear();

        assertThat(cart.itemCount()).isEqualTo(0);
        assertThat(cart.total()).isEqualTo(0.0);
    }

    /** Branch: getItems returns unmodifiable list */
    @Test
    void getItemsShouldReturnUnmodifiableList() {

        cart.addItem(apple, 1);

        assertThatThrownBy(() ->
                cart.getItems().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }

    /** Branch: toString should contain cart information */
    @Test
    void toStringShouldContainSummaryInformation() {
    cart.addItem(apple, 2);

    String result = cart.toString();

    assertThat(result)
            .contains("items=1")
            .contains("total=");
}
}
