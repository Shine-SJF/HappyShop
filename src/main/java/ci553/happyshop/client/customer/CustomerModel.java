package ci553.happyshop.client.customer;
import ci553.happyshop.catalogue.*;
import ci553.happyshop.storageAccess.DatabaseRW;
import ci553.happyshop.orderManagement.OrderHub;
import ci553.happyshop.utility.StorageLocation;
import ci553.happyshop.utility.ProductListFormatter;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// This class includes TODO comments in addToTrolley() and checkout()
// indicating possible extension ideas to explore.
public class CustomerModel {
    public CustomerView cusView; //part of MVC
    private DatabaseRW databaseRW; //Interface type, not specific implementation
    //Benefits: Flexibility: Easily change the database implementation.
    private static final double MIN_PAYMENT = 5.00;
    private static final int MAX_QUANT = 50;

    private Product searchResult = null; // product found from search
    private Trolley trolley = new OrangisedTrolley(); // holds the products currently in the customer's trolley
    // Notice window shown when products have insufficient stock
    private RemoveProductNotifier removeProductNotifier;

    // Data passed to CustomerView for UI updates (including search, trolley and receipt page)
    private String searchResultImageName = "imageHolder.jpg";
    // Image file name representing the current search result.
    // - Product image if a product is found
    // - Default placeholder image otherwise
    private String searchResultProductText = "No product has been searched yet";
    // Textual representation of the product from the search result.
    // - Shows product details (e.g. "0001, 40-inch TV, ...") if found
    // - Otherwise shows a status message
    private String trolleyContentsText = "";
    // Textual representation of current trolley contents,
    // used for display in the Trolley page
    private String receiptContentsText = "";
    // Textual representation of the generated receipt after checkout,
    // used for display in the Receipt page

    // Dependency Injection via constructor
    public CustomerModel(DatabaseRW databaseRW) {
        this.databaseRW = databaseRW;
    }

    //SELECT productID, description, image, unitPrice,inStock quantity
    void search() {
        String productId = cusView.tfId.getText().trim();
        if (!productId.isEmpty()) {
            searchResult = databaseRW.searchProductById(productId); //search database
            if (searchResult != null && searchResult.getStockQuantity() > 0) {
                double unitPrice = searchResult.getUnitPrice();
                String description = searchResult.getProductDescription();
                int stock = searchResult.getStockQuantity();

                String baseInfo = String.format("Product_Id: %s\n%s,\nPrice: £%.2f", productId, description, unitPrice);
                String quantityInfo = stock < 100 ? String.format("\n%d units left.", stock) : "";
                searchResultProductText = baseInfo + quantityInfo;
                System.out.println(searchResultProductText);
            } else {
                searchResult = null;
                searchResultProductText = "No Product was found with ID " + productId;
                System.out.println("No Product was found with ID " + productId);
            }
        } else {
            searchResult = null;
            searchResultProductText = "Please type ProductID";
            System.out.println("Please type ProductID.");
        }
        updateView();
    }

    void addToTrolley() {
        closeNotifier();
        if (searchResult != null) {
            // Add the selected product to the trolley.
            // Currently this simply appends the product to the end of the list.
            // TODO: Improve the organisation of the trolley (see class Trolley).
            trolley.addProduct(searchResult);
            // Build a formatted string so the trolley contents can be displayed in the UI
            trolleyContentsText = ProductListFormatter.buildString(trolley.getProducts());
        } else {
            searchResultProductText = "Please search and get an available product before adding to trolley";
            System.out.println("must search and get an available product before add to trolley");
        }
        receiptContentsText = ""; // Clear receipt to switch back to trolleyPage (receipt shows only when not empty)
        updateView();
    }

    public void checkOut() {
        if (!trolley.getProducts().isEmpty()) {

            // checks min order amount  and excess quant. validators 'thorws' and except is handeled here
            try {
                validateQuant(trolley);
                validatePayment(trolley);
            } catch (ExcessOrderQuantExcption e) {
                handleExcessiveQuant(e);
                updateView();
                return; // stops checkout but can be pressed again
            } catch (UnderMinPaymentExpt e) {
                // Trolley isnt going to be reset as cus can add more to hit min payment just noto comes

                searchResult = null;
                searchResultProductText = e.getMessage() + "\nMinimum order amount is $5. Please add more to your basket";
                System.out.println(e.getMessage());
                updateView();
                return;


            }
            ArrayList<Product> groupedProducts = groupProductsById(trolley.getProducts());


            ArrayList<Product> insufficientProducts = databaseRW.purchaseStocks(groupedProducts);

            if (insufficientProducts.isEmpty()) { // If stock is sufficient for all products
                //get OrderHub and tell it to make a new Order
                OrderHub orderHub = OrderHub.getOrderHub();
                Order theOrder = orderHub.newOrder(trolley.getProducts());
                trolley.clear();
                trolleyContentsText = "";
                searchResult = null;
                searchResultProductText = "Thank you for shopping with us.";
                receiptContentsText = String.format(
                        "Order_ID: %s\nOrdered_Date_Time: %s\n%s",
                        theOrder.getOrderId(),
                        theOrder.getOrderedDateTime(),
                        ProductListFormatter.buildString(theOrder.getProductList())
                );
                System.out.println(receiptContentsText);
            } else { // Some products have insufficient stock — build an error message to inform the customer
                StringBuilder errorMsg = new StringBuilder();
                for (Product p : insufficientProducts) {
                    errorMsg.append("\u2022 " + p.getProductId()).append(", ")
                            .append(p.getProductDescription()).append(" (Only ")
                            .append(p.getStockQuantity()).append(" available, ")
                            .append(p.getOrderedQuantity()).append(" requested)\n");
                }
                searchResult = null;

                //TODO
                // Add the following logic here:
                // 1. Remove products with insufficient stock from the trolley.
                // 2. Trigger a message window to notify the customer about the insufficient stock, rather than directly changing displayLaSearchResult.
                //You can use the provided RemoveProductNotifier class and its showRemovalMsg method for this purpose.
                //remember close the message window where appropriate (using method closeNotifierWindow() of RemoveProductNotifier class)

                for (Product p : insufficientProducts){
                    trolley.getProducts().removeIf(t -> t.getProductId().equals(p.getProductId()));
                }
                trolleyContentsText = ProductListFormatter.buildString(trolley.getProducts());

                closeNotifier();
                removeProductNotifier = new RemoveProductNotifier();
                removeProductNotifier.cusView = cusView;
                removeProductNotifier.showRemovalMsg(errorMsg.toString());

                searchResultProductText = "Checkout failed due to insufficient stock for the following products:\n" + errorMsg.toString();
                System.out.println("stock is not enough");
            }
        } else {
            trolleyContentsText = "Your trolley is empty";
            System.out.println("Your trolley is empty");
        }
        updateView();
    }

    private void closeNotifier() {
        if (removeProductNotifier != null) {
            removeProductNotifier.closeNotifierWindow();
            removeProductNotifier = null;
        }
    }

    // calls throw if any order quant is above max_quant
    private void validateQuant(Trolley trolley) throws ExcessOrderQuantExcption {
        ArrayList<Product> tooMany = new ArrayList<>();
        for (Product p : trolley.getProducts()) {
            if (p.getOrderedQuantity() > MAX_QUANT) {
                tooMany.add(p);

            }
        }
        if (!tooMany.isEmpty()) {
            throw new ExcessOrderQuantExcption(tooMany, MAX_QUANT);
        }
    }

    private void validatePayment(Trolley trolley) throws UnderMinPaymentExpt {
        double total = 0;
        for (Product p : trolley.getProducts()) {
            total += p.getUnitPrice() * p.getOrderedQuantity();

        }
        if (total < MIN_PAYMENT) {
            throw new UnderMinPaymentExpt(total, MIN_PAYMENT);

        }
    }

    private void handleExcessiveQuant(ExcessOrderQuantExcption e) {
        StringBuilder msg = new StringBuilder();
        for (Product p : e.getOffendingProducts()) {
            msg.append("\u2022 " + p.getProductId()).append(", ")
                    .append(p.getProductDescription()).append(" (you ordered ")
                    .append(p.getOrderedQuantity()).append(", the maximum is ")
                    .append(e.getMaxQuant()).append(", so it was reduced to ")
                    .append(e.getMaxQuant()).append(")\n");
            p.setOrderedQuantity(e.getMaxQuant()); // these are the real trolley objects
        }
        searchResult = null;
        trolleyContentsText = ProductListFormatter.buildString(trolley.getProducts());
        closeNotifier();
        removeProductNotifier = new RemoveProductNotifier();
        removeProductNotifier.cusView = cusView;
        removeProductNotifier.showRemovalMsg(msg.toString());
        searchResultProductText = "Removed some products to fix the maximum order quantity. Please see the notice window for more info";
    }

        /**
         * Groups products by their productId to optimize database queries and updates.
         * By grouping products, we can check the stock for a given `productId` once, rather than repeatedly
         */
        private ArrayList<Product> groupProductsById (ArrayList < Product > proList) {
            Map<String, Product> grouped = new HashMap<>();
            for (Product p : proList) {
                String id = p.getProductId();
                if (grouped.containsKey(id)) {
                    Product existing = grouped.get(id);
                    existing.setOrderedQuantity(existing.getOrderedQuantity() + p.getOrderedQuantity());
                } else {
                    // Make a shallow copy to avoid modifying the original
                    grouped.put(id, new Product(p.getProductId(), p.getProductDescription(),
                            p.getProductImageName(), p.getUnitPrice(), p.getOrderedQuantity(), p.getStockQuantity()));
                }
            }
            return new ArrayList<>(grouped.values());
        }

        void cancel () {
            closeNotifier();
            trolley.clear();
            trolleyContentsText = "";
            updateView();
        }

        void closeReceipt () {
            receiptContentsText = "";
        }

        void updateView () {
            if (searchResult != null) {
                searchResultImageName = searchResult.getProductImageName();
                String relativeImageUrl = StorageLocation.imageFolder + searchResultImageName; //relative file path, eg images/0001.jpg
                // Get the full absolute path to the image
                Path imageFullPath = Paths.get(relativeImageUrl).toAbsolutePath();
                searchResultImageName = imageFullPath.toUri().toString(); //get the image full Uri then convert to String
                System.out.println("Image absolute path: " + imageFullPath); // Debugging to ensure path is correct
            } else {
                searchResultImageName = "imageHolder.jpg";
            }
            cusView.update(searchResultImageName, searchResultProductText, trolleyContentsText, receiptContentsText);
        }
        // extra notes:
        //Path.toUri(): Converts a Path object (a file or a directory path) to a URI object.
        //File.toURI(): Converts a File object (a file on the filesystem) to a URI object

        //for test
        public Trolley getTrolley () {
            return trolley;
        }
    }

