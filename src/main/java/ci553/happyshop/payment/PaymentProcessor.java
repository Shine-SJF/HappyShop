package ci553.happyshop.payment;

/**
 * Contract for taking a payment in HappyShop.
 * The checkout code calls this interface, so the payment system behind it can
 * be changed without changing the checkout logic.
 */

public interface PaymentProcessor {

    /**
     * Attempts to take a payment from an account.
     *
     * @param accountNumber the account to charge
     * @param password      the account password
     * @param amount        the amount to pay
     * @return true if the payment succeeded, false otherwise
     */

    boolean pay(String accountNumber, String password, double amount);
}
