package ci553.happyshop.payment;

import com.atmbanksimulator.Bank;

/**
 * Adapter that lets HappyShop pay through the reused ATM bank simulator.
 * It implements PaymentProcessor and translates a payment request into
 * Bank login, withdraw and logout calls.
 */

public class AtmPaymentAdapter implements PaymentProcessor {
    private final Bank bank;

    public AtmPaymentAdapter(Bank bank) {
        this.bank = bank;
    }

    /**
     * Takes a payment from the given bank account.
     * The amount is rounded up to a whole pound because the ATM simulator
     * only withdraws whole numbers.
     *
     * @param accountNumber the account to charge
     * @param password      the account password
     * @param amount        the amount to pay
     * @return true if the withdrawal succeeded; false if the amount is not
     *         positive, the login fails or the withdrawal is refused
     */

    @Override
    public boolean pay(String accountNumber, String password, double amount) {
        if (amount <= 0 || !bank.login(accountNumber, password)) {
            return false;
        }
        String result = bank.withdraw((int) Math.ceil(amount));
        bank.logout();
        return result.equals("success");
    }
}