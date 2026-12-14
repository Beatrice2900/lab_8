package controller;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import javafx.stage.Window;


import java.util.Optional;


/**
 * Utility class for showing dialog windows (errors, information, confirmations).
 */
public final class MessageAlert {

    private MessageAlert() {}

    public static Optional<ButtonType> show(Node owner, Alert.AlertType type, String header, String message, ButtonType... buttons){

        Alert alert = new Alert(type, message, buttons);
        alert.setHeaderText(header);
        Window window = owner.getScene() == null ? null : owner.getScene().getWindow();
        if(window != null ){
            alert.initOwner(window);
        }
        return alert.showAndWait();
    }

    public static void error(Node owner, String header, String message){
        show(owner, Alert.AlertType.ERROR, header, message);
    }

    public static void info(Node owner, String header, String message){
        show(owner, Alert.AlertType.INFORMATION, header, message);
    }

    public static boolean confirm(Node owner, String header, String message){
        return show(owner, Alert.AlertType.CONFIRMATION, header, message, ButtonType.YES, ButtonType.NO)
                .orElse(ButtonType.NO) == ButtonType.YES;
    }
}
