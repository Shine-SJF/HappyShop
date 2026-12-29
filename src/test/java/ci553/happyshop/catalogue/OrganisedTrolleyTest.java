package ci553.happyshop.catalogue;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class OrganisedTrolleyTest {

    @Test
    void addProduct_mergesDuplicatesAndSortsById() {
        // ARRANGE — an organised trolley
        OrganisedTrolley trolley = new OrganisedTrolley();

        // ACT — add 0003 (qty 1), a TV, 0003 again (qty 2), a kettle — out of order
        trolley.addProduct(new Product("0003", "Toaster", "0003.jpg", 15.19, 100));
        trolley.addProduct(new Product("0001", "40-inch TV", "0001.jpg", 299.99, 10));
        Product moreToast = new Product("0003", "Toaster", "0003.jpg", 15.19, 100);
        moreToast.setOrderedQuantity(2);
        trolley.addProduct(moreToast);
        trolley.addProduct(new Product("0002", "Kettle", "0002.jpg", 22.50, 50));

        // ASSERT — the duplicate merged, so 3 lines not 4
        assertEquals(3, trolley.size());

        // ASSERT — the merged quantity is 1 + 2 = 3
        assertEquals(3, trolley.findById("0003").getOrderedQuantity());

        // ASSERT — the lines are sorted by product ID
        ArrayList<Product> items = trolley.getProducts();
        assertEquals("0001", items.get(0).getProductId());
        assertEquals("0002", items.get(1).getProductId());
        assertEquals("0003", items.get(2).getProductId());
    }

    @Test
    void addProduct_sameObjectAddedThreeTimes_quantityIsThree() {
        OrganisedTrolley trolley = new OrganisedTrolley();
        Product p = new Product("0001", "40-inch TV", "0001.jpg", 299.99, 10); // quantity defaults to 1
        trolley.addProduct(p);
        trolley.addProduct(p);
        trolley.addProduct(p);
        assertEquals(1, trolley.size());
        assertEquals(3, trolley.findById("0001").getOrderedQuantity());
    }
}