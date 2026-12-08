package ci553.happyshop.catalogue;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MergeAndSortTest {

    @Test
    void mergesDuplicateProducts() {
        // Arrange: an empty trolley
        ArrayList<Product> trolley = new ArrayList<>();
        Product first  = new Product("0001", "Test product", "0001.jpg", 1.00, 1, 10);
        Product second = new Product("0001", "Test product", "0001.jpg", 1.00, 2, 10);

        // Act: add the same product twice
        MergeAndSort.mergeProduct(trolley, first);
        MergeAndSort.mergeProduct(trolley, second);

        // Assert: one line, with quantity 1 + 2 = 3
        assertEquals(1, trolley.size());
        assertEquals(3, trolley.get(0).getOrderedQuantity());
    }
}
