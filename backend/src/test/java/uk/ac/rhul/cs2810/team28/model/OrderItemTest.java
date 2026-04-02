package uk.ac.rhul.cs2810.team28.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderItem;
import uk.ac.rhul.cs2810.team28.model.order.OrderItemStatus;

class OrderItemTest {

    private OrderItem orderItem;

    @BeforeEach
    void setUp() {
        orderItem = new OrderItem();
    }

    @Test
    void testSetAndGetId() {
        Long id = 1L;
        orderItem.setId(id);
        assertEquals(id, orderItem.getId());
    }

    @Test
    void testSetAndGetOrder() {
        Order order = new Order();
        orderItem.setOrder(order);
        assertEquals(order, orderItem.getOrder());
    }

    @Test
    void testSetAndGetMenuItem() {
        MenuItem menuItem = new MenuItem();
        orderItem.setMenuItem(menuItem);
        assertEquals(menuItem, orderItem.getMenuItem());
    }

    @Test
    void testSetAndGetQuantity() {
        Integer quantity = 5;
        orderItem.setQuantity(quantity);
        assertEquals(quantity, orderItem.getQuantity());
    }

    @Test
    void testSetAndGetPriceAtOrderTime() {
        Double price = 10.99;
        orderItem.setPriceAtOrderTime(price);
        assertEquals(price, orderItem.getPriceAtOrderTime());
    }

    @Test
    void testSetAndGetCostPriceAtOrderTime() {
        Double costPrice = 5.50;
        orderItem.setCostPriceAtOrderTime(costPrice);
        assertEquals(costPrice, orderItem.getCostPriceAtOrderTime());
    }

    @Test
    void testGetCostPriceAtOrderTimeNull() {
        orderItem.setCostPriceAtOrderTime(null);
        assertEquals(0.0, orderItem.getCostPriceAtOrderTime());
    }

    @Test
    void testSetAndGetSpecialInstructions() {
        String instructions = "No onions";
        orderItem.setSpecialInstructions(instructions);
        assertEquals(instructions, orderItem.getSpecialInstructions());
    }

    @Test
    void testSetAndGetItemStatus() {
        OrderItemStatus status = OrderItemStatus.READY;
        orderItem.setItemStatus(status);
        assertEquals(status, orderItem.getItemStatus());
    }
}
