package ci553.happyshop.payment;

import com.atmbanksimulator.Bank;

public class AtmPaymentAdapter implements PaymentProcessor {
    private final Bank bank;

    public AtmPaymentAdapter(Bank bank) {
        this.bank = bank;
    }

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