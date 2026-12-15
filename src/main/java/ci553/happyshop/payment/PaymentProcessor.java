package ci553.happyshop.payment;

public interface PaymentProcessor {
    boolean pay(String accountNumber, String password, double amount);
}
