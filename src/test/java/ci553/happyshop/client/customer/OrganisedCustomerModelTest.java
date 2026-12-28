package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.OrganisedTrolley;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrganisedCustomerModelTest {
    @Test
    void organisedCustomerModel_buildsOrganisedTrolley() {
        // ARRANGE — an organised CustomerModel
        CustomerModel model = new OrganisedCustomerModel(new FakeDatabaseRW());
        //ASSERT - instanceof to test if trolley is organisedTrolley, returns boolean.
        assertTrue(model.getTrolley() instanceof OrganisedTrolley);
    }
}
