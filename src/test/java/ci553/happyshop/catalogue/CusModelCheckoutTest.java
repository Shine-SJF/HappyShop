package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

public class CusModelCheckoutTest {

    @Test
    void databaseIsNotCalledWhenOrderIsUnderMinimum() {
        // Arrange: a fake database and a fake screen
        DatabaseRW db = mock(DatabaseRW.class);
        CustomerModel model = new CustomerModel(db);
        model.cusView = mock(CustomerView.class);

        // a £4.99 order, which is under the £5 minimum
        model.getTrolley().addProduct(
                new Product("0001", "Test", "0001.jpg", 4.99, 1, 100));

        // Act
        model.checkOut();

        // Assert: the database was never asked to buy anything
        verify(db, never()).purchaseStocks(any());
    }
}
