package shopeasy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A mutable shopping cart that holds {@link CartItem}s.
 *
 * <p><strong>Contracts (Task 3 – Design by Contract):</strong>
 *
 * <p><strong>Invariant:</strong> total() is always >= 0 after any operation.
 */
public class ShoppingCart {

    private final List<CartItem> items = new ArrayList<>();

    /**
     * Adds a product to the cart. If the product already exists,
     * quantities are combined.
     *
     * Pre-condition:
     * product != null
     * quantity > 0
     *
     * Post-condition:
     * cart contains product
     */
    public void addItem(Product product, int quantity) {

        // Pre-conditions
        assert product != null : "Product must not be null";
        assert quantity > 0 : "Quantity must be > 0";

        int previousSize = items.size();

        for (CartItem item : items) {

            if (item.getProduct().getId().equals(product.getId())) {

                item.setQuantity(item.getQuantity() + quantity);

                // Post-condition
                assert item.getQuantity() > 0;
                assert total() >= 0;

                return;
            }
        }

        items.add(new CartItem(product, quantity));

        // Post-condition
        assert items.size() >= previousSize;
        assert total() >= 0;
    }

    /**
     * Removes all units of the product.
     */
    public void removeItem(String productId) {
        items.removeIf(
                item -> item.getProduct().getId().equals(productId)
        );

        assert total() >= 0;
    }

    /**
     * Updates quantity.
     */
    public void updateQuantity(String productId, int quantity) {

        // ORİJİNAL davranışı geri getiriyoruz
        if (quantity <= 0)
            throw new IllegalArgumentException(
                    "Quantity must be > 0"
            );

        for (CartItem item : items) {

            if (item.getProduct().getId().equals(productId)) {

                item.setQuantity(quantity);

                assert total() >= 0;

                return;
            }
        }

        throw new IllegalArgumentException(
                "Product not found in cart: " + productId
        );
    }

    /**
     * Applies discount.
     *
     * Pre-condition:
     * 0 <= discountRate <=100
     *
     * Post-condition:
     * discounted <= total()
     */
    public double applyDiscount(double discountRate) {

        // Pre-condition
        assert discountRate >= 0 &&
                discountRate <= 100
                : "Discount rate must be in [0,100]";

        double rawTotal = total();

        double discounted =
                rawTotal -
                (rawTotal * discountRate / 100);

        // Post-condition
        if (discountRate > 0) {
            assert discounted <= rawTotal;
        }

        assert discounted >= 0;

        return discounted;
    }

    public double total() {

        double sum = 0;

        for (CartItem item : items) {
            sum += item.subtotal();
        }

        assert sum >= 0;

        return sum;
    }

    public int itemCount() {
        return items.size();
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void clear() {
        items.clear();

        assert total() == 0;
    }

    @Override
    public String toString() {
        return String.format(
                "ShoppingCart{items=%d, total=%.2f}",
                items.size(),
                total()
        );
    }
}
