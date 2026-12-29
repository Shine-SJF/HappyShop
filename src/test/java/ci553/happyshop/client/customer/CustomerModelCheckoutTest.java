package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class CustomerModelCheckoutTest {
    @Test
    void checkout_withInsufficientStock_removesItemAndNotifies() {
        // ARRANGE
        DatabaseRW fakeDb = new FakeDatabaseRW();
        CustomerModel model = new CustomerModel(fakeDb);
        model.cusView = mock(CustomerView.class);
        model.removeProductNotifier = mock(RemoveProductNotifier.class);

        Product p = new Product("0001", "40-inch TV", "0001.jpg", 299.99, 100);
        p.setOrderedQuantity(60);              // > 50 → FakeDatabaseRW reports it insufficient
        model.getTrolley().addProduct(p);

        // ACT
        model.checkOut();

        // ASSERT — the short item was removed from the trolley
        assertTrue(model.getTrolley().getProducts().isEmpty());
        // ASSERT — the customer was notified via the popup
        verify(model.removeProductNotifier).showRemovalMsg(any());
    }
}