/*
Ciaran - testing making different account types
Standard accounts = normal accounts like we have now
Student accounts = withdrawal limit of 200 per transaction
Prime accounts = supports overdraft of up to 1000

Currently does the exact same thing as BankAccount_Old because there's currently no way to add different account types. Will fix tomorrow
*/

package com.atmbanksimulator;
// There is probably a less convoluted way to do this but it's the way I'm doing it


// ===== 📚🌐BankAccount (Domain / Service / Business Logic) =====

// BankAccount class:
// - Stores instance variables for account number, password, balance and account type
// - Provides methods to withdraw, deposit, check balance, etc.


// Stock BankAccount class. Used for standard accounts
// Account operations are also held here. Other account types override the default behaviour (for example to support overdrafts)
public class BankAccount {
    protected String accNumber = "";
    protected String accPasswd = "";
    protected int balance = 0;

    public BankAccount() {}

    public BankAccount(String a, String p, int b) {
        accNumber = a;
        accPasswd = p;
        balance = b;
    }

    // Withdraw money from this account.
    // Returns true if successful, or false if the amount is negative or exceeds the current balance.
    public String withdraw( int amount ) {
        if (amount < 0 || balance < amount) {
            return "insufficientFunds";
        } else {
            balance = balance - amount;  // subtract amount from balance
            return "success";
        }
    }

    // deposit the amount of money into this account.
    // Return true if successful,or false if the amount is negative
    public boolean deposit( int amount ) {
        if (amount < 0) {
            return false;
        } else {
            balance = balance + amount;  // add amount to balance
            return true;
        }
    }

    // Getter for the account balance
    // Returns the current balance of this account
    public int getBalance() {
        return balance;
    }

    // Getter for the account number
    public String getAccNumber() {
        return accNumber;
    }
    // Getter for the account password
    public String getaccPasswd() {
        return accPasswd;
    }
    public String getAccType() {
        return "standard";
    }
}

class StudentAccount extends BankAccount {
    public StudentAccount(String a, String p, int b) {
        super(a, p, b);
    }

    // Override the withdraw method for student accounts.
    // Student accounts have a withdrawal limit of 200 per transaction.
    // Returns "withdrawalLimit" if transaction is over 200.
    // Returns "insufficientFunds" if not enough money in account. Otherwise performs operation and returns "success".
    @Override
    public String withdraw( int amount ) {
        if (amount < 0 || balance < amount) {
            return "insufficientFunds";
        } else if (amount > 200) {
            return "withdrawLimit";
        } else {
            balance = balance - amount;
            return "success";
        }
    }
    // Overrides the getAccType method for student accounts.
    // Returns "student" instead of "standard".
    @Override
    public String getAccType() {
        return "student";
    }
}
class PrimeAccount extends BankAccount {
    public PrimeAccount(String a, String p, int b) {
        super(a, p, b);
    }

    // Overrides the withdraw method for prime accounts.
    // Prime accounts have access to an overdraft of up to 1000.
    // Returns "insufficientFunds" if overdraft is maxed out (balance less than -1000).
    // Otherwise performs operation and returns "success".
    @Override
    public String withdraw( int amount ) {
        if (( balance - amount ) < -1000) {
            return "insufficientFunds";
        }
        else {
            balance = balance - amount;
            return "success";
        }
    }

    // Overrides the getAccType method for prime accounts.
    // Returns "prime" instead of "standard".
    @Override
    public String getAccType() {
        return "prime";
    }
}

