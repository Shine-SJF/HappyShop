package ci553.happyshop.catalogue;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TrolleyQuantityTest {

    @Test
    void increaseQuantity_belowStock_incrementsByOne() {
        // ARRANGE — one line, ordered 1, plenty of stock (10)
        Trolley trolley = new Trolley();
        trolley.addProduct(new Product("0001", "40-inch TV", "0001.jpg", 299.99, 10));

        // ACT
        trolley.increaseQuantity("0001");

        // ASSERT — went from 1 to 2
        assertEquals(2, trolley.findById("0001").getOrderedQuantity());
    }

    @Test
    void increaseQuantity_atStockCeiling_doesNotExceedStock() {
        // ARRANGE — ordered 1, stock only 3  (6-arg constructor: ordered, then stock)
        Trolley trolley = new Trolley();
        trolley.addProduct(new Product("0001", "40-inch TV", "0001.jpg", 299.99, 1, 3));

        // ACT — try to push past stock: 1 -> 2 -> 3 -> (blocked)
        trolley.increaseQuantity("0001"); // 2
        trolley.increaseQuantity("0001"); // 3  == stock
        trolley.increaseQuantity("0001"); // should stay at 3, not become 4

        // ASSERT — the '<' boundary held; never went above stock
        assertEquals(3, trolley.findById("0001").getOrderedQuantity());
    }

    @Test
    void decreaseQuantity_aboveOne_decrementsByOne() {
        // ARRANGE — ordered 2
        Trolley trolley = new Trolley();
        trolley.addProduct(new Product("0001", "40-inch TV", "0001.jpg", 299.99, 2, 10));

        // ACT
        trolley.decreaseQuantity("0001");

        // ASSERT — went from 2 to 1
        assertEquals(1, trolley.findById("0001").getOrderedQuantity());
    }

    @Test
    void decreaseQuantity_hitsZero_removesTheLine() {
        // ARRANGE — ordered 1
        Trolley trolley = new Trolley();
        trolley.addProduct(new Product("0001", "40-inch TV", "0001.jpg", 299.99, 1, 10));

        // ACT — one step down should empty and remove the line
        trolley.decreaseQuantity("0001");

        // ASSERT — line gone entirely
        assertEquals(0, trolley.size());
        assertNull(trolley.findById("0001"));
    }
}
