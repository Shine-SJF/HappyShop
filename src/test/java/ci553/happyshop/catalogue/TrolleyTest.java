package ci553.happyshop.catalogue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class TrolleyTest {

    private Trolley trolley;

    @BeforeEach
    void setUp() {
        trolley = new Trolley();
    }

    @Test
    void emptyTrolleyHasNoProducts() {
        assertTrue(trolley.getProducts().isEmpty());
    }

    @Test
    void singleProductIsAdded() {
        trolley.addProduct(new Product("0001", "TV", 10.0, 2));
        ArrayList<Product> list = trolley.getProducts();
        assertEquals(1, list.size());
        assertEquals(2, list.get(0).getOrderedQuantity());
    }

    @Test
    void duplicateProductsAreMerged() {
        trolley.addProduct(new Product("0001", "TV", 10.0, 2));
        trolley.addProduct(new Product("0001", "TV", 10.0, 3));
        ArrayList<Product> list = trolley.getProducts();
        assertEquals(1, list.size());
        assertEquals(5, list.get(0).getOrderedQuantity());
    }

    @Test
    void productsAreSortedById() {
        trolley.addProduct(new Product("0003", "Radio", 5.0, 1));
        trolley.addProduct(new Product("0001", "TV", 10.0, 1));
        trolley.addProduct(new Product("0002", "Phone", 7.0, 1));
        ArrayList<Product> list = trolley.getProducts();
        assertEquals("0001", list.get(0).getProductId());
        assertEquals("0002", list.get(1).getProductId());
        assertEquals("0003", list.get(2).getProductId());
    }

    @Test
    void mergeKeepsOrderingWithOtherProducts() {
        trolley.addProduct(new Product("0002", "Phone", 7.0, 1));
        trolley.addProduct(new Product("0001", "TV", 10.0, 1));
        trolley.addProduct(new Product("0002", "Phone", 7.0, 4));
        ArrayList<Product> list = trolley.getProducts();
        assertEquals(2, list.size());
        assertEquals("0001", list.get(0).getProductId());
        assertEquals(5, list.get(1).getOrderedQuantity());
    }

    @Test
    void clearEmptiesTrolley() {
        trolley.addProduct(new Product("0001", "TV", 10.0, 1));
        trolley.clear();
        assertTrue(trolley.getProducts().isEmpty());
    }
}