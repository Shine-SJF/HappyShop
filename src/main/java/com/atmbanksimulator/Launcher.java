package com.atmbanksimulator;

import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Launcher extends Application {

    @Override
    public void start(Stage stage) {

        Label title = new Label("🏦 ATM Banking Simulator");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #1e3a8a;");

        Label subtitle = new Label("Secure • Fast • Easy Banking");
        subtitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #374151;");

        Label message = new Label("Press Start Banking to continue to the ATM.");
        message.setStyle("-fx-font-size: 14px; -fx-text-fill: #4b5563;");

        Button startButton = new Button("Start Banking");
        startButton.setStyle(
                "-fx-font-size: 17px;" +
                        "-fx-padding: 12 35;" +
                        "-fx-background-radius: 20;" +
                        "-fx-background-color: #2563eb;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;"
        );

        Button exitButton = new Button("Exit");
        exitButton.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-padding: 8 25;" +
                        "-fx-background-radius: 15;" +
                        "-fx-background-color: #ef4444;" +
                        "-fx-text-fill: white;"
        );

        Label warning = new Label("Never share your PIN or account details.");
        warning.setStyle("-fx-font-size: 12px; -fx-text-fill: gray;");

        VBox layout = new VBox(22, title, subtitle, message, startButton, exitButton, warning);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #dbeafe, #ffffff);" +
                        "-fx-padding: 40;"
        );

        Scene welcomeScene = new Scene(layout, 550, 450);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1.2), layout);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        startButton.setOnMouseEntered(e ->
                startButton.setStyle(
                        "-fx-font-size: 17px;" +
                                "-fx-padding: 12 35;" +
                                "-fx-background-radius: 20;" +
                                "-fx-background-color: #1d4ed8;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-weight: bold;"
                )
        );

        startButton.setOnMouseExited(e ->
                startButton.setStyle(
                        "-fx-font-size: 17px;" +
                                "-fx-padding: 12 35;" +
                                "-fx-background-radius: 20;" +
                                "-fx-background-color: #2563eb;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-weight: bold;"
                )
        );

        startButton.setOnAction(e -> {
            FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.5), layout);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);

            fadeOut.setOnFinished(event -> {
                try {
                    Main atm = new Main();
                    atm.start(stage);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            fadeOut.play();
        });

        exitButton.setOnAction(e -> showGoodbyePage(stage));

        stage.setTitle("ATM Simulator");
        stage.setScene(welcomeScene);
        stage.show();

        fadeIn.play();
    }

    private void showGoodbyePage(Stage stage) {
        Label title = new Label("Goodbye 👋");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #1e3a8a;");

        Label message = new Label("Thank you for using the ATM Banking Simulator.");
        message.setStyle("-fx-font-size: 15px; -fx-text-fill: #374151;");

        Button restartButton = new Button("Return to Welcome Page");
        restartButton.setStyle(
                "-fx-font-size: 15px;" +
                        "-fx-padding: 10 25;" +
                        "-fx-background-radius: 15;" +
                        "-fx-background-color: #2563eb;" +
                        "-fx-text-fill: white;"
        );

        Button closeButton = new Button("Close");
        closeButton.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-padding: 8 25;" +
                        "-fx-background-radius: 15;" +
                        "-fx-background-color: #ef4444;" +
                        "-fx-text-fill: white;"
        );

        VBox layout = new VBox(25, title, message, restartButton, closeButton);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #ffffff, #dbeafe);" +
                        "-fx-padding: 40;"
        );

        Scene scene = new Scene(layout, 550, 450);

        restartButton.setOnAction(e -> start(stage));
        closeButton.setOnAction(e -> stage.close());

        stage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}