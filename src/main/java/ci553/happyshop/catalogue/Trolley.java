package ci553.happyshop.catalogue;

import java.util.ArrayList;
import java.util.Collections;

public class Trolley {

    private ArrayList<Product> products = new ArrayList<>();

    /**
     * Adds a product to the trolley.
     * If a product with the same ID is already in the trolley, the ordered
     * quantities are combined instead of adding a second entry. Otherwise a copy
     * of the product is added, and the trolley is sorted by product ID.
     *
     * @param product the product to add
     */
    public void addProduct(Product product) {
        for(Product p: products) {
            if(product.getProductId().equals(p.getProductId())){
                p.setOrderedQuantity(p.getOrderedQuantity()+product.getOrderedQuantity());
                return;
            }
        }
        Product copy = new Product(
                product.getProductId(),
                product.getProductDescription(),
                product.getUnitPrice(),
                product.getOrderedQuantity()
        );
        products.add(copy); // add a copy so the caller's object isn't modified
        Collections.sort(products); // keep the trolley ordered by product ID
    }
    /**
     * Removes the trolley entry with the given product ID.
     * Because the trolley merges duplicate products, at most one entry matches.
     *
     * @param productId the ID of the product to remove
     */
    public void removeProductById(String productId) {
        products.removeIf(p -> p.getProductId().equals(productId));
    }

    public ArrayList<Product> getProducts() {
        return products;
    }

    public void clear() {
        products.clear();
    }
}
