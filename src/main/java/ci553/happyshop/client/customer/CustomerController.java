package ci553.happyshop.client.customer;

public class CustomerController {
    public CustomerModel cusModel;

    public void doAction(String action) {
        switch (action) {
            case "Search":
                cusModel.search();
                break;
            case "Add to Trolley":
                cusModel.addToTrolley();
                break;
            case "Cancel":
                cusModel.cancel();
                break;
            case "Check Out":
                cusModel.checkOut();
                break;
            case "OK & Close":
                cusModel.closeReceipt();
                break;
            case "Search Keyword":
                cusModel.searchByKeyword();
                break;
        }
    }

    public void doAction(String action, String productId) {
        switch (action) {
            case "Increase":
                cusModel.increaseQuantity(productId);
                break;
            case "Decrease":
                cusModel.decreaseQuantity(productId);
                break;
            case "Remove":
                cusModel.removeFromTrolley(productId);
                break;
        }
    }

}
