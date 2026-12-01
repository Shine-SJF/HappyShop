package ci553.happyshop.catalogue;
import java.util.ArrayList;


public class ExcessOrderQuantExcption extends Exception {

    private final ArrayList<Product> offendingProducts;
    private final int maxQuant;

    public ExcessOrderQuantExcption(ArrayList<Product> offendingProducts, int maxQuant){
        super("Some products exceed the max order quantity of " + maxQuant + ".");
        this.offendingProducts = new ArrayList<>(offendingProducts);
        this.maxQuant = maxQuant;

    }

    public ArrayList<Product> getOffendingProducts() {
        return offendingProducts;}

    public int getMaxQuant() {
        return maxQuant;
    }
}

