package com.atmbanksimulator;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

// ===== 🙂 View (Eyes / Ears / Nose / Mouth / Face) =====

// The View class creates the GUI for the application.
// It does not know anything about business logic;
// it only updates the display when notified by the UIModel.
public class View {
    int H = 500;         // Height of window pixels
    int W = 500;         // Width  of window pixels

    Controller controller; // Reference to the Controller (part of the MVC setup)

    // Components (controls and layout) of the user interface
    private Label laMsg;        // Message label, e.g. shows "Welcome to ATM" at startup (not the window title)
    private TextField tfInput;  // Input field where numbers typed on the keypad appear
    private TextArea taResult;  // Output area where instructions and results are displayed
    private ScrollPane scrollPane; // Provides scrollbars around the TextArea
    private GridPane grid;      // Main layout container (grid-based)
    private TilePane buttonPane;// Container for ATM keypad buttons (tiled layout)
    public boolean soundEnabled = false; //declaration of soundEnabled for other classes
    private CheckBox voiceAssist;
    private String currentMessage = ""; // keeps track of the current ATM state message

    public boolean isVoiceAssistEnabled() {
        return voiceAssist.isSelected();
    }
    // start() is called from Main to set up the UI.
    // Important: create controls here (not in the constructor or as field initializers),
    // so that everything is initialized in the correct order.
    // Inside start(Stage window) after setting up your label

    public void update(String msg, String tfInputMsg, String taResultMsg) {
        currentMessage = msg;           // keep track of current state
        laMsg.setText(com.atmbanksimulator.ItOrEn.translate(currentMessage));
        tfInput.setText(tfInputMsg);
        taResult.setText(taResultMsg);
        taResult.setText(com.atmbanksimulator.ItOrEn.translate(taResultMsg));

        if (isVoiceAssistEnabled()) {
            playSound(currentMessage); // play the sound for the current state
        }
    }

    private void refreshUI() {
        update(currentMessage, tfInput.getText(), taResult.getText());
    }

    private void playSound(String message) {
        switch (message) {
            case "Welcome to the ATM":
                SoundPlayer.play("Welcome_to_the_ATM");
                break;
            case "You are not logged in":
                SoundPlayer.play("You_are_not_logged_in");
                break;
            case "Account Number Accepted":
                SoundPlayer.play("AcNuAcpt");
                break;
            case "Logged In":
                SoundPlayer.play("Logged_in");
                break;
            case "Invalid Amount":
                SoundPlayer.play("Invalid_amount");
                break;
            case "Deposit Successful":
                SoundPlayer.play("Deposit_successful");
                break;
            case "Withdraw Successful":
                SoundPlayer.play("Withdraw_successful");
                break;
            case "Invalid new password":
                SoundPlayer.play("Invalid_password");
                break;
            case "password changed":
                SoundPlayer.play("Password_changed");
                break;
            case "Input cleared":
                SoundPlayer.play("Input_cleared");
                break;
            case "Thank you for using the Bank ATM":
                SoundPlayer.play("Thanks");
                break;
            default:
                // Optional: no sound for unrecognized messages
                break;
        }
    }

    public void start(Stage window) {
        // Create the user interface component objects.
        // The ATM UI is organized as a vertical grid with four main parts:
        // 1. A message label
        // 2. A text field showing numbers
        // 3. A text area showing transaction results, summaries, and user instructions
        // 4. A tiled panel of buttons
        grid = new GridPane(); // top layout
        grid.setId("Layout");  // assign an id to be used in css file
        buttonPane = new TilePane(); //
        buttonPane.setId("Buttons"); // assign an id to be used in css file

        Button englishBtn = new Button("EN");
        Button italianBtn = new Button("IT");

        HBox langBox = new HBox(10, englishBtn, italianBtn);
        langBox.setAlignment(Pos.CENTER_RIGHT);

        grid.add(langBox, 0, 0);

        englishBtn.setOnAction(e -> {
            com.atmbanksimulator.ItOrEn.setLanguage("EN");
            refreshUI();
        });

        italianBtn.setOnAction(e -> {
            ItOrEn.setLanguage("IT");
            refreshUI();
        });

        // controls
        laMsg = new Label("Welcome to Bank-ATM");  // Message bar at the top
        grid.add(laMsg, 0, 0);// Add to GUI at the top


        tfInput = new TextField();     // text field for numbers
        tfInput.setEditable(false);// Read only (user can't type in)
        grid.add(tfInput, 0, 1);    // Add to GUI on second row

        taResult = new TextArea();         // text area for instructions, transaction results
        taResult.setEditable(false);       // Read only
        scrollPane = new ScrollPane();    // create a scrolling window
        scrollPane.setContent(taResult);   // put the text area 'inside' the scrolling window
        grid.add(scrollPane, 0, 2);    // add the scrolling window to GUI on third row

        // Define the button layout as a 2D array of text labels.
        // Empty strings ("") represent blank spaces in the grid.
        String buttonTexts[][] = {
                {"7", "8", "9", "", "Dep", ""},
                {"4", "5", "6", "", "W/D", "Cre"},
                {"1", "2", "3", "", "Bal", "Fin"},
                {"CLR", "0", "", "", "Chg", "Ent"}
        };
        // Initialize the checkbox
        voiceAssist = new CheckBox("Voice Assist ?");
        voiceAssist.setSelected(false);


        HBox hbox = new HBox(voiceAssist);
        hbox.setAlignment(Pos.CENTER);
        hbox.setPadding(new Insets(10, 0, 10, 0));
        grid.add(hbox, 0, 4);
        voiceAssist.setOnAction(e -> {
            soundEnabled = voiceAssist.isSelected();
            if (soundEnabled && currentMessage != null && !currentMessage.isEmpty()) {
                playSound(currentMessage);
            }
        });

        // Build the button panel, loop through the array
        // - For non-empty strings, create a Button
        // - For empty strings, add an empty Text element as a spacer
        // Add all elements to the buttonPane (a tiled pane),
        // then place the buttonPane into the main grid as the fourth row.
        for (String[] row : buttonTexts) {
            for (String text : row) {
                if (text.length() >= 1) {
                    // non-empty string - make a button
                    Button btn = new Button(text);
                    btn.setOnAction(this::buttonClicked);
                    // Register event handler: call buttonClicked() whenever this button is pressed
                    buttonPane.getChildren().add(btn);    // add this button to tiled pane
                } else {
                    // empty string - make an empty Text element as a spacer
                    buttonPane.getChildren().add(new Text());
                }
            }
        }
        grid.add(buttonPane, 0, 3); // add the tiled pane of buttons to the main grid

        // add the complete GUI to the window and display it
        Scene scene = new Scene(grid, W, H);
        scene.getStylesheets().add("atm.css"); // tell to use our css file
        window.setScene(scene);
        window.setTitle("ATM-Bank Simulator"); //set window title
        window.show();
    }

    // This is how the View talks to the Controller
    // This method is called when a button is pressed
    // It fetches the label on the button and passes it to the controller's process method
    private void buttonClicked(ActionEvent event) {
        // this line asks the event to provide the actual Button object that was clicked
        Button b = ((Button) event.getSource());
        String text = b.getText();   // get the button label
        System.out.println("View::buttonClicked: label = " + text);
        controller.process(text);  // Pass it to the controller's process method
    }
}

    // This method is called by the UIModel whenever the UIModel changes.
    // It receives updated information from the UIModel and displays them in the GUI.
    // - msg → shown in the top message label
    // - tfInputMsg → shown in the text field (user input area)
    // - taResultMsg → shown in the text area (instructions / results)
