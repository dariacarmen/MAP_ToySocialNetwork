package socialnetwork.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
/**
 * Shows messages to the user: information, errors and confirmations.
 * Errors are shown only with their message, without a stack trace.
 */
public class MessageAlert {
    /**
     * Shows an information message.
     * @param owner the window that owns the message
     * @param text  the text of the message
     */
    public static void showMessage(Stage owner, String text) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(owner);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }
    /**
     * Shows an error message.
     * @param owner the window that owns the message
     * @param text  the text of the error
     */
    public static void showErrorMessage(Stage owner, String text) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(owner);
        alert.setTitle("Eroare");
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }
    /**
     * Asks the user to confirm an operation.
     * @param owner the window that owns the message
     * @param text  the question
     * @return {@code true} if the user pressed OK
     */
    public static boolean confirm(Stage owner, String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(owner);
        alert.setHeaderText(null);
        alert.setContentText(text);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
