package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Task 5 – Mocks & Stubs (Chapter 6)
 */
@ExtendWith(MockitoExtension.class)
class OrderProcessorMockTest {

    @Mock
    private InventoryService inventoryService;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private OrderProcessor orderProcessor;

    private ShoppingCart cart;
    private Product widget;
    private Product phone;

    @BeforeEach
    void setUp() {
        cart   = new ShoppingCart();

        widget = new Product("P001", "Widget", 25.0, 100);
        phone  = new Product("P002", "Phone", 500.0, 50);
    }

    /**
     * Happy Path:
     * Inventory available + payment successful
     * => Order should be created.
     */
    @Test
    void process_inventoryOkAndPaymentOk_returnsOrder() {

        cart.addItem(widget, 2);

        when(inventoryService.isAvailable(widget, 2))
                .thenReturn(true);

        when(paymentGateway.charge("customer-1", 50.0))
                .thenReturn(true);

        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNotNull();
        assertThat(order.getCustomerId()).isEqualTo("customer-1");
        assertThat(order.getTotal()).isEqualTo(50.0);

        verify(paymentGateway).charge("customer-1", 50.0);
    }

    /**
     * Inventory Failure:
     * One product unavailable
     * => return null
     * => payment must NEVER happen
     */
    @Test
    void process_inventoryFails_returnsNullAndDoesNotCharge() {

        cart.addItem(widget, 2);

        when(inventoryService.isAvailable(widget, 2))
                .thenReturn(false);

        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNull();

        verify(paymentGateway, never())
                .charge(anyString(), anyDouble());
    }

    /**
     * Payment Failure:
     * Inventory ok but payment rejected
     * => return null
     */
    @Test
    void process_paymentFails_returnsNull() {

        cart.addItem(widget, 2);

        when(inventoryService.isAvailable(widget, 2))
                .thenReturn(true);

        when(paymentGateway.charge("customer-1", 50.0))
                .thenReturn(false);

        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNull();

        verify(paymentGateway)
                .charge("customer-1", 50.0);
    }

    /**
     * Partial Quantity Failure:
     * First product available, second unavailable
     * => return null
     * => payment must never happen
     */
    @Test
    void process_partialInventoryFailure_returnsNull() {

        cart.addItem(widget, 1);
        cart.addItem(phone, 1);

        when(inventoryService.isAvailable(widget, 1))
                .thenReturn(true);

        when(inventoryService.isAvailable(phone, 1))
                .thenReturn(false);

        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNull();

        verify(paymentGateway, never())
                .charge(anyString(), anyDouble());
    }

    /**
     * Empty cart should throw exception.
     */
    @Test
    void process_emptyCart_shouldThrowException() {

        assertThatThrownBy(() ->
                orderProcessor.process("customer-1", cart))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("cart must not be empty");
    }

    /**
     * Null cart should throw exception.
     */
    @Test
    void process_nullCart_shouldThrowException() {

        assertThatThrownBy(() ->
                orderProcessor.process("customer-1", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * Blank customer id should throw exception.
     */
    @Test
    void process_blankCustomerId_shouldThrowException() {

        cart.addItem(widget, 1);

        assertThatThrownBy(() ->
                orderProcessor.process(" ", cart))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
