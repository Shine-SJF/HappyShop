package ci553.happyshop.catalogue;

public class UnderMinPaymentExpt extends Exception {

    private final double total;
    private final double minimum;

    public UnderMinPaymentExpt(double total, double minimum){
        super(String.format("Order total £%.2f is below minimum payment of £%.2f.", total, minimum));
        this.total = total;
        this.minimum = minimum;



    }

    public double getTotal(){ return total; }
    public double getMinimum() {return minimum; }


}
