package ci553.happyshop.catalogue;

import java.util.ArrayList;
import java.util.Collections;

public class Trolley {

    private ArrayList<Product> products = new ArrayList<>();

    public int size(){
        return products.size(); //returns the number of products lines in the trolley
    }

    public int totalItems(){
        int total = 0;
        for (Product p: products){
            total += p.getOrderedQuantity();
        }
        return total; //returns the total quantity of items in the trolley
    }
    public Product findById(String productId) {
        for (Product p : products) {
            if (p.getProductId().equals(productId)) {
                return p; // found it — hand back the actual product
            }
        }
        return null; // looked everywhere — not here
    }

    public boolean contains(String productId){
        return findById(productId) != null; //found something = not null
    }

    public void addProduct(Product product) {
        products.add(product);
    }

    public void removeById(String productId) {
        products.removeIf(p -> p.getProductId().equals(productId));
    }

    public void increaseQuantity(String productId) {
        Product p = findById(productId);
        if (p != null  && p.getOrderedQuantity() < p.getStockQuantity()) {
            p.setOrderedQuantity(p.getOrderedQuantity() + 1);
        }
    }

    public void decreaseQuantity(String productId) {
        Product p = findById(productId);
        if (p != null) {
            p.setOrderedQuantity(p.getOrderedQuantity() - 1);
            if(p.getOrderedQuantity()<=0){
                removeById(productId);
            }
        }
    }

    public ArrayList<Product> getProducts() {
        return products;
    }

    public void clear() {
        products.clear();
    }
}
