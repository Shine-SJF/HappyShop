package ci553.happyshop.catalogue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class StockShortageTest {

    @Test
    void removeProductById_removesOnlyMatchingProduct() {
        Trolley trolley = new Trolley();
        trolley.addProduct(new Product("0001", "TV", 10.0, 1));
        trolley.addProduct(new Product("0002", "Radio", 5.0, 2));
        trolley.addProduct(new Product("0003", "Phone", 20.0, 1));

        trolley.removeProductById("0002");

        assertEquals(2, trolley.getProducts().size());
        assertEquals("0001", trolley.getProducts().get(0).getProductId());
        assertEquals("0003", trolley.getProducts().get(1).getProductId());
    }

    @Test
    void removeProductById_unknownId_leavesTrolleyUnchanged() {
        Trolley trolley = new Trolley();
        trolley.addProduct(new Product("0001", "TV", 10.0, 1));

        trolley.removeProductById("9999");

        assertEquals(1, trolley.getProducts().size());
    }

    @Test
    void removeProductById_emptyTrolley_doesNotFail() {
        Trolley trolley = new Trolley();

        trolley.removeProductById("0001");

        assertTrue(trolley.getProducts().isEmpty());
    }

    @Test
    void removeProductById_removesMergedEntryCompletely() {
        Trolley trolley = new Trolley();
        trolley.addProduct(new Product("0001", "TV", 10.0, 1));
        trolley.addProduct(new Product("0001", "TV", 10.0, 2));

        trolley.removeProductById("0001");

        assertTrue(trolley.getProducts().isEmpty());
    }
}