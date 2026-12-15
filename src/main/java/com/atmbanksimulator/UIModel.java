package com.atmbanksimulator;

import javafx.scene.control.CheckBox;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
// ===== &#xD83E;&#xDDE0; UIModel (Brain) =====

// The UIModel represents all the actual content and functionality of the app
// For the ATM, it keeps track of the information shown in the display
// (the laMsg and two tfInput boxes), and the interaction with the bank, executes
// commands provided by the controller and tells the view to update when
// something changes
public class UIModel {
    CheckBox voiceAssist;
    View view; // Reference to the View (part of the MVC setup
    private com.atmbanksimulator.Bank bank; // The ATM communicates with this Bank

    // The ATM UIModel can be in one of three states:
    // 1. Waiting for an account number
    // 2. Waiting for a password
    // 3. Logged in (ready to process requests for the logged-in account)
    // We represent each state with a String constant.
    // The 'final' keyword ensures these values cannot be changed.
    private final String STATE_ACCOUNT_NO = "account_no";
    private final String STATE_PASSWORD = "password";
    private final String STATE_LOGGED_IN = "logged_in";
    private final String STATE_NEW_ACCOUNT = "new_account";
    private final String STATE_NEW_ACCOUNT_NO = "new_account_no";
    private final String STATE_NEW_ACCOUNT_PASSWORD = "new_account_password";
    private final String STATE_NEW_ACCOUNT_TYPE = "new_account_type";

    // Variables representing the state and data of the ATM UIModel
    private String state = STATE_ACCOUNT_NO;    // Current state of the ATM
    private String accNumber = "";         // Account number being typed
    private String accPasswd = "";         // Password being typed
    private String newAccType = ""; // Used for creating new accounts

    // Variables shown on the View display

    private String message;                // Message label text
    private String numberPadInput;         // Current number displayed in the TextField (as a string)
    private String result;                 // Contents of the TextArea (may be multiple lines)

    // UIModel constructor: pass a Bank object that the ATM interacts with
    public UIModel(Bank bank) {
        this.bank = bank;
    }

    // Initialize the ATM UIModel: this method is called by Main when starting the app
    // - Set state to STATE_ACCOUNT_NO
    // - Clear the numberPadInput - numbers displayed in the TextField
    // - Display the welcome message and user instructions

    //SoundPlayer SoundPlayer;

    public void initialise() {
        setState(STATE_ACCOUNT_NO);
        numberPadInput = "";
        message = "Welcome to the ATM";
        result = "Enter your account number\nFollowed by \"Ent\" to log in\nOr \"Cre\" to create account";
        update();
    }

    // Reset the ATM UIModel after an invalid action or logout:
    // - Set state to STATE_ACCOUNT_NO
    // - Clear the numberPadInput
    // - Display the provided message and user instructions
    private void reset(String msg) {
        setState(STATE_ACCOUNT_NO);
        numberPadInput = "";
        message = msg;
        result = "Enter your account number\nFollowed by \"Ent\" to log in\nOr \"Cre\" to create account";
    }

    // Change the ATM state and print a debug message whenever the state changes
    private void setState(String newState)
    {
        if ( !state.equals(newState) )
        {
            String oldState = state;
            state = newState;
            System.out.println("UIModel::setState: changed state from "+ oldState + " to " + newState);
        }
    }

    // These process**** methods are called by the Controller
    // in response to specific button presses on the GUI.

    // Handle a number button press: append the digit to numberPadInput
    public void processNumber(String numberOnButton) {
        // Optional extension:
        // Improve feedback by showing what the number is being entered for based on the current state.
        // e.g.  if state is STATE_ACCOUNT_NO, display "Receiving Account Number, Beep 5 received"
        numberPadInput += numberOnButton;
        message = "Beep! " + numberOnButton + " received";
        update();
    }

    // Handle the Clear button: reset the current number stored in numberPadInput
    public void processClear() {
        // Optional extension:
        // Improve feedback by showing what was cleared depending on the current state.
        // e.g. if state is STATE_ACCOUNT_NO, display "Account Number cleared: 123"
        if (!numberPadInput.isEmpty()) {
            numberPadInput = "";
            message = "Input Cleared";
            update();
        }
    }

    // Handle the Enter button.
    // This is a more complex method: pressing Enter causes the ATM to change state,
    // progressing from STATE_ACCOUNT_NO → STATE_PASSWORD → STATE_LOGGED_IN,
    // and back to STATE_ACCOUNT_NO when logging out.
    public void processEnter()
    {
        
        // The action depends on the current ATM state
        switch ( state )
        {
            case STATE_ACCOUNT_NO:
                // Waiting for a complete account number
                // If nothing was entered, reset with "Invalid Account Number"
                if (numberPadInput.equals("")) {
                    message = "Invalid Account Number";
                    reset(message);




                }



                else{
                    // Save the entered number as accNumber, clear numberPadInput,
                    // update the state to expect password, and provide instructions
                    accNumber = numberPadInput;
                    numberPadInput = "";
                    setState(STATE_PASSWORD);
                    message = "Account Number Accepted";
                    result = "Now enter your password\nFollowed by \"Ent\"";

                }
                break;

            case STATE_PASSWORD:
                    // Waiting for a password
                    // Save the typed number as accPasswd, clear numberPadInput,
                    // then contact the bank to attempt login
                int maxtries=0;
                accPasswd = numberPadInput;
                numberPadInput = "";
                if ( bank.login(accNumber, accPasswd) )
                {
                    // Successful login: change state to STATE_LOGGED_IN and provide instructions
                    setState(STATE_LOGGED_IN);
                    message = "Logged In";
                    result = "Now enter the amount\nThen press transaction\n(Dep = Deposit, W/D = Withdraw)\n or Chg to change password";

                } else {
                    // Login failed: reset ATM and display error
                    message = "Login failed: Unknown Account/Password";
                    reset(message);

                }
                break;
            case STATE_NEW_ACCOUNT_TYPE:
                switch (numberPadInput) {
                    case "1":
                        newAccType = "standard";
                        break;
                    case "2":
                        newAccType = "student";
                        break;
                    case "3":
                        newAccType = "prime";
                        break;
                    default:
                        message = "Invalid Account Type";
                        reset(message);
                        break;
                }
                numberPadInput = "";
                message = "New Account Type Accepted:";
                result = "Now enter a password\nFollowed by \"Ent\"\nPassword must be at least 5 digits.";
                setState(STATE_NEW_ACCOUNT_PASSWORD);
                break;

            case STATE_NEW_ACCOUNT_PASSWORD:
                accPasswd = numberPadInput;
                int Length = accPasswd.length();
                numberPadInput = "";
                // Ciaran - check if an account with the same number already exists in addition to length checking
                if ( Length>=5 && !(bank.doesAccExist(Integer.parseInt(accNumber))))
                {
                    bank.addBankAccount(accNumber, accPasswd, 0, newAccType);
                    System.out.println("DEBUG: New Account Created");
                    reset("New Account #" + accNumber + " Created Successfully");
                } else if (bank.doesAccExist(Integer.parseInt(accNumber))){
                    message = "Account number already in use\nEnter new Account Number";
                    reset(message);
                }
                else {
                    message = "New account failed password is not long enough \n Enter new Account Number again";
                    reset(message);
                }
                break;


            case STATE_LOGGED_IN:
            default:
                // Do nothing for other states (user is already logged in)
        }

        update(); // Refresh the GUI to show messages and input
    }

    /**
     * Parses a string into a valid transaction amount.
     * - If the string is empty, invalid, or consists only of zeros, returns 0.
     * - Otherwise, returns the integer value.
     *
     * Purpose:
     * Helper method for validating user-entered amounts in transactions (Deposit, Withdraw, etc.).
     *
     * Note: If you later add features like Transfer, this method can be reused.
     */
    private int parseValidAmount(String number) {
        if (number.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(number);
        } catch (NumberFormatException e) {
            return 0; // Invalid input -> treated as 0
        }
    }

    // Handle the Balance button:
    // - If the user is logged in, retrieve the current balance and update messages/results accordingly
    // - Otherwise, reset the ATM and display an error message
    public void processBalance() {
        if (state.equals(STATE_LOGGED_IN)) {
            numberPadInput = "";
            int balance = bank.getBalance();      // Get the numeric balance
            if ( balance < 0 ) {
                // Add balance to 1000 to get current overdraft usage.
                // Balance is negative in this code section (so add instead of subtracting)
                int overdraft = 1000 + bank.getBalance();
                message = "Balance Available";
                result = "Your Balance is: " + balance + "\nOverdraft Remaining: " + overdraft;
            }
            message = "Balance Available";
            result = "Your Balance is: " + balance;
            if (view.soundEnabled){
                com.atmbanksimulator.NumberSpeaker.speak(balance);
            }

        } else {
            reset("You are not logged in");
        }
        update();
    }

    // Handle the Withdraw button:
    // If the user is logged in, attempt to withdraw the amount entered;
    // otherwise, reset the ATM and display an error message.
    // Reads the amount from numberPadInput, validates it, and updates messages/results accordingly.
    public void processWithdraw() {
        if (state.equals(STATE_LOGGED_IN)) {
            int amount = parseValidAmount(numberPadInput);
            if (amount > 0) {
                if(bank.withdraw( amount ).equals("success")) {
                    if (bank.getBalance() < 0) {
                        int overdraft = 1000 + bank.getBalance();
                        message = "Withdraw Successful";
                        result = "Withdrawn: " + numberPadInput + "\nOverdraft Remaining: " + overdraft;
                    } else {
                        message = "Withdraw Successful";
                        result = "Withdrawn: " + numberPadInput;
                    }
                    if (view.soundEnabled) {
                        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

                        scheduler.schedule(() -> {
                            com.atmbanksimulator.NumberSpeaker.speak(amount);
                            scheduler.shutdown(); // clean up after running
                        }, 4500, TimeUnit.MILLISECONDS);
                    }
                } else if(bank.withdraw( amount ).equals("withdrawLimit")) {
                    message = "Withdraw Failed: Transaction Limit";
                    result = "Requested transaction too big.\nTransactions are limited for this account.\nReduce transaction amount and try again.";
                } else{
                    message = "Withdraw Failed: Insufficient Funds";
                    result = "Now enter the amount\nThen press transaction\n(Dep = Deposit, W/D = Withdraw)";
                }
            }
            else{
                message = "Invalid Amount";
                result = "Now enter the amount\nThen press transaction\n(Dep = Deposit, W/D = Withdraw)";
            }
            numberPadInput = "";
        }
        else {
            reset("You are not logged in");
        }
        update();
    }

    // Handle the Deposit button:
    // - If the user is logged in, deposit the amount entered into the bank
    // - Reads the amount from numberPadInput, validates it, and updates messages/results accordingly
    // - Otherwise, reset the ATM and display an error message
    public void processDeposit() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        if (state.equals(STATE_LOGGED_IN)) {
            int amount = parseValidAmount(numberPadInput);
            if (amount > 0) {
                bank.deposit( amount );
                message = "Deposit Successful";
                result = "Deposited: " + numberPadInput;
                if (view.soundEnabled){
                    scheduler.schedule(() -> {
                        com.atmbanksimulator.NumberSpeaker.speak(amount);
                    }, 4500, TimeUnit.MILLISECONDS);
                }

            }
            else {
                message = "Invaild Amount";
                result = "Now enter the amount or new password\nThen press transaction\n(Dep = Deposit, W/D = Withdraw)";
            }
            numberPadInput = "";
        }
        else {
            reset("You are not logged in");
        }
        update();
    }
    public void changePassword()
    {
        int passwordLength = numberPadInput.length();
        if(state.equals(STATE_LOGGED_IN)&& passwordLength>=5) //if password longer than 5 numbers or 5
        {
            message="password changed"; //message shown
            accPasswd = numberPadInput;
            result="new password: "+accPasswd;
            numberPadInput = "";
            if (view.soundEnabled){
                NumberSpeaker.speak(Integer.parseInt(accPasswd));
            }
        }
        else
        {
            message = "Invalid new password"; //message shown
            result = "Enter valid password \n and press Chg to change password";

        }
        update();
    }
    public void CreateNewAccount()
    {
        setState(STATE_NEW_ACCOUNT_NO);
        // The action depends on the current ATM state
        switch ( state )
        {
            // Set ATM to new account mode only if the user isn't logged in
            case STATE_NEW_ACCOUNT_NO:
                // Waiting for a complete account number
                // If nothing was entered, reset with "Invalid Account Number"
                if (numberPadInput.equals("")) {
                    message = "Invalid Account Number";
                    reset(message);
                }
                else{
                    // Save the entered number as accNumber, clear numberPadInput,
                    // update the state to expect password, and provide instructions
                    accNumber = numberPadInput;
                    
                    numberPadInput = "";
                    message = "New Account Number Accepted:";
                    result = "Now select an account type\nFollowed by \"Ent\"\n1: Standard\n2: Student\n3: Prime";
                    setState(STATE_NEW_ACCOUNT_TYPE);
                }
                break;
            case STATE_NEW_ACCOUNT_TYPE:
                // Make sure the entered account type is not blank
                if (numberPadInput.equals("")) {
                    message = "Invalid Account Type";
                    reset(message);
                } else {
                    switch (numberPadInput) {
                        case "1":
                            newAccType = "standard";
                            break;
                        case "2":
                            newAccType = "student";
                            break;
                        case "3":
                            newAccType = "prime";
                            break;
                        default:
                            message = "Invalid Account Type";
                            reset(message);
                            break;
                    }
                    numberPadInput = "";
                    message = "New Account Type Accepted:";
                    result = "Now enter a password\nFollowed by \"Ent\"\nPassword must be at least 5 digits long.";
                    setState(STATE_NEW_ACCOUNT_PASSWORD);
                }
                break;
            case STATE_NEW_ACCOUNT_PASSWORD :
                if (numberPadInput.equals("")) {
                    message = "Invalid Account Password";
                    reset(message);
                } else {
                    accPasswd = numberPadInput;
                    if (accPasswd.length() >= 5) {
                        bank.addBankAccount(accNumber, accPasswd, 0, newAccType);
                        System.out.println("DEBUG: New Account Created");
                        reset("New Account #" + accNumber + " Created Successfully");
                    } else {
                        message = "New account failed password is not long enough\nEnter new Account Number again";
                        reset(message);
                    }
                }
                break;
                // Do nothing for other states (user is already logged in)
        }
        update();
    }

    // Handle the Finish button:
    // - If the user is logged in, log out
    // - Otherwise, reset the ATM and display an error message
    public void processFinish() {
        if (state.equals(STATE_LOGGED_IN) ) {
            reset("Thank you for using the Bank ATM");
            bank.logout();
        } else {
            reset("You are not logged in");
        }
        update();
    }

    // Handle unknown or invalid buttons for the current state:
    // - Reset the ATM and display an "Invalid Command" message
    public void processUnknownKey(String action) {
        reset("Invalid Command");
        update();
    }

    // Notify the View of changes by calling its update method
    private void update() {
        view.update(message,numberPadInput, result);
    }

}

