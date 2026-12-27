package ci553.happyshop.client.customer;
import ci553.happyshop.catalogue.OrganisedTrolley;
import ci553.happyshop.catalogue.Trolley;
import ci553.happyshop.storageAccess.DatabaseRW;

public class OrganisedCustomerModel extends CustomerModel{
    public OrganisedCustomerModel(DatabaseRW databaseRW) {
        super(databaseRW);
    }
    @Override
    protected Trolley createTrolley() {
        return new OrganisedTrolley();
    }
}
