package ci553.happyshop.catalogue;

import java.util.Collections;

public class OrganisedTrolley extends Trolley {
    @Override
    public void addProduct(Product product) {
        Product existing = findById(product.getProductId());
        if (existing != null) {
            existing.setOrderedQuantity(existing.getOrderedQuantity() + product.getOrderedQuantity());
        } else {
            super.addProduct(new Product(
                    product.getProductId(), product.getProductDescription(),
                    product.getProductImageName(), product.getUnitPrice(),
                    product.getOrderedQuantity(), product.getStockQuantity()));
        }
        Collections.sort(getProducts());
    }
}
