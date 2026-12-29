package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class CustomerModelSearchTest {

    @Test
    void search_outOfStockProduct_showsOutOfStockMessage() {
        CustomerModel model = new CustomerModel(mock(DatabaseRW.class));
        Product outOfStock = new Product("0001", "40-inch TV", "0001.jpg", 299.99, 0);

        model.applySearchResult("0001", outOfStock);

        assertEquals("Product 0001 is currently out of stock", model.getSearchResultText());
        assertNull(model.getSearchResult());    // unavailable item can't be added
    }

    @Test
    void search_notFoundProduct_showsNotFoundMessage() {
        CustomerModel model = new CustomerModel(mock(DatabaseRW.class));

        model.applySearchResult("9999", null);

        assertEquals("No product was found with ID 9999", model.getSearchResultText());
        assertNull(model.getSearchResult());
    }
}
