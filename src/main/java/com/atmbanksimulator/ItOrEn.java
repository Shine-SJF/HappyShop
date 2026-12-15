package com.atmbanksimulator;
public class ItOrEn {
    private static String currentLanguage = "EN";

    public static void setLanguage(String lang) {
        currentLanguage = lang;
    }

    public static String getLanguage() {
        return currentLanguage;
    }

    public static String translate(String message) {


            if (currentLanguage.equals("IT")) {
                   if (message.contains("Enter your account number")) {
                       return "Inserisci il numero di conto\nPremi \"Ent\" per accedere\nOppure \"Cre\" per creare un account";
                }
                   if (message.contains("Now enter your password")) {
                       return "Inserisci la password\nPremi \"Ent\" per continuare";
                }
                   if (message.contains("Now enter the amount")) {
                       return "Inserisci l'importo\nPoi scegli l'operazione\n(Dep = Deposito, W/D = Prelievo)\nOppure Chg per cambiare password";
                }
                   if (message.contains("Deposited:")) {
                       return message.replace("Deposited:", "Depositato:");
                }
                   if (message.contains("Withdrawn:")) {
                       return message.replace("Withdrawn:", "Prelevato:");
                }
                   if (message.contains("Your Balance is:")) {
                       return message.replace("Your Balance is:", "Il tuo saldo è:");
                }
                   if (message.contains("Enter valid password")) {
                       return "Inserisci una password valida\nPremi Chg per cambiarla";
                }
                   if (message.contains("Beep!")) {
                       return message.replace("Beep!", "Bip!")
                            .replace("received", "ricevuto");
                }
                   if (message.contains("Now select an account type")) {
                       return "Seleziona il tipo di conto\nPremi \"Ent\" per continuare\n1: Standard\n2: Studente\n3: Premium";
                }
                   if (message.contains("Now enter a password")) {
                       return "Inserisci una password\nPremi \"Ent\" per continuare\nLa password deve avere almeno 5 cifre";
                }
                   if (message.contains("Account number already in use")) {
                       return "Numero di conto già in uso\nInserisci un nuovo numero di conto";
                }
                   if (message.contains("Login failed")) {
                       return "Accesso fallito: account o password non validi";
                }
                   if (message.contains("New Account") && message.contains("Created Successfully")) {
                       return message
                            .replace("New Account", "Nuovo conto")
                            .replace("Created Successfully", "creato con successo");
                }
                switch (message) {


                    case "Welcome to the ATM":
                        return "Benvenuto al Bancomat";

                    case "You are not logged in":
                        return "Non sei connesso";

                    case "Account Number Accepted":
                        return "Numero conto accettato";

                    case "Logged In":
                        return "Accesso effettuato";

                    case "Deposit Successful":
                        return "Deposito riuscito";

                    case "Withdraw Successful":
                        return "Prelievo riuscito";

                    case "invalid amount":
                        return "Importo non valido";

                    case "Invalid new password":
                        return "Password non valida";

                    case "password changed":
                        return "Password cambiata";

                    case "Input cleared":
                        return "Input cancellato";

                    case "Invalid Account Number":
                        return "Numero di conto non valido";

                    case "Thank you for using the Bank ATM":
                        return "Grazie per aver usato il Bancomat";

                    case "New Account Number Accepted:":
                        return "Nuovo numero di conto accettato:";

                    case "New Account Type Accepted:":
                        return "Tipo di conto accettato:";

                    case "Balance Available":
                        return "Saldo disponibile";


                    default:
                        return message;
                }
            }

            return message; // default English
        }
    }
