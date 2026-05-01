package org.example.clientsevermsgexample;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.URL;
import java.util.ResourceBundle;

public class ClientView implements Initializable {

    @FXML private Button button_send;
    @FXML private TextField tf_message;
    @FXML private ScrollPane sp_main;
    @FXML private VBox vbox_messages;

    private DataOutputStream dos;
    private boolean connected = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        button_send.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");
        button_send.setDisable(true);

        button_send.setOnAction(e -> sendMessage());
        tf_message.setOnAction(e -> sendMessage());

        // Connect to server in background thread
        new Thread(this::connectToServer).start();
    }

    private void connectToServer() {
        addSystemMessage("Connecting to server...");

        // Retry a few times in case server isn't ready yet
        for (int attempt = 1; attempt <= 10; attempt++) {
            try {
                Socket socket = new Socket("localhost", 6666);
                connected = true;
                addSystemMessage("Connected! You can now chat as User 1.");
                Platform.runLater(() -> button_send.setDisable(false));

                dos = new DataOutputStream(socket.getOutputStream());
                DataInputStream dis = new DataInputStream(socket.getInputStream());

                // Listen for messages from server
                while (connected) {
                    try {
                        String msg = dis.readUTF();
                        if (msg.equalsIgnoreCase("exit")) {
                            addSystemMessage("Server disconnected.");
                            connected = false;
                            Platform.runLater(() -> button_send.setDisable(true));
                            break;
                        }
                        addReceivedMessage(msg);
                    } catch (IOException e) {
                        addSystemMessage("Connection lost.");
                        connected = false;
                        Platform.runLater(() -> button_send.setDisable(true));
                        break;
                    }
                }
                return; // exit retry loop on success

            } catch (IOException e) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        addSystemMessage("Could not connect. Make sure User 2 (server) is open first.");
    }

    private void sendMessage() {
        String msg = tf_message.getText().trim();
        if (msg.isEmpty() || !connected) return;

        try {
            dos.writeUTF(msg);
            dos.flush();
            addSentMessage(msg);
            Platform.runLater(() -> tf_message.clear());
        } catch (IOException e) {
            addSystemMessage("Failed to send: " + e.getMessage());
        }
    }

    private void addSentMessage(String message) {
        Platform.runLater(() -> {
            HBox hbox = new HBox();
            hbox.setAlignment(Pos.CENTER_RIGHT);
            hbox.setPadding(new Insets(5, 10, 5, 40));

            TextFlow bubble = new TextFlow(new Text(message));
            bubble.setStyle("-fx-background-color: #DCF8C6; -fx-background-radius: 12; -fx-padding: 8 12 8 12;");
            bubble.setMaxWidth(300);

            Label name = new Label("User 1  ");
            name.setFont(Font.font("Arial", FontWeight.BOLD, 10));
            name.setTextFill(Color.GRAY);

            VBox msgBox = new VBox(2, name, bubble);
            msgBox.setAlignment(Pos.CENTER_RIGHT);
            hbox.getChildren().add(msgBox);
            vbox_messages.getChildren().add(hbox);
            scrollToBottom();
        });
    }

    private void addReceivedMessage(String message) {
        Platform.runLater(() -> {
            HBox hbox = new HBox();
            hbox.setAlignment(Pos.CENTER_LEFT);
            hbox.setPadding(new Insets(5, 40, 5, 10));

            TextFlow bubble = new TextFlow(new Text(message));
            bubble.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 12; -fx-padding: 8 12 8 12; -fx-border-color: #e0e0e0; -fx-border-radius: 12;");
            bubble.setMaxWidth(300);

            Label name = new Label("User 2");
            name.setFont(Font.font("Arial", FontWeight.BOLD, 10));
            name.setTextFill(Color.web("#2196F3"));

            VBox msgBox = new VBox(2, name, bubble);
            hbox.getChildren().add(msgBox);
            vbox_messages.getChildren().add(hbox);
            scrollToBottom();
        });
    }

    private void addSystemMessage(String message) {
        Platform.runLater(() -> {
            HBox hbox = new HBox();
            hbox.setAlignment(Pos.CENTER);
            hbox.setPadding(new Insets(4, 10, 4, 10));

            Label lbl = new Label(message);
            lbl.setStyle("-fx-background-color: #e8e8e8; -fx-background-radius: 8; -fx-padding: 4 10 4 10; -fx-text-fill: #777;");
            lbl.setFont(Font.font("Arial", 11));

            hbox.getChildren().add(lbl);
            vbox_messages.getChildren().add(hbox);
            scrollToBottom();
        });
    }

    private void scrollToBottom() {
        Platform.runLater(() -> sp_main.setVvalue(1.0));
    }
}

