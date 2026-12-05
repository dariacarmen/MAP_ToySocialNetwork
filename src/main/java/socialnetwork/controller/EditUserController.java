package socialnetwork.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import socialnetwork.domain.Utilizator;
import socialnetwork.domain.validators.ValidationException;
import socialnetwork.exceptions.RepositoryException;
import socialnetwork.exceptions.ServiceException;
import socialnetwork.service.Service;
/**
 * Controller of the window for adding or modifying a user (edit-user-view.fxml).
 * It receives the selected user, or {@code null} when a new user is added.
 */
public class EditUserController {
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    private Service service;
    private Stage dialogStage;
    private Utilizator user;
    /**
     * Gives the controller the service, its window and the user to modify.
     *
     * @param service     the service of users
     * @param dialogStage the window of this controller
     * @param user        the user to modify, or {@code null} for a new user
     */
    public void setService(Service service, Stage dialogStage, Utilizator user) {
        this.service = service;
        this.dialogStage = dialogStage;
        this.user = user;
        if (user != null) {
            firstNameField.setText(user.getFirstName());
            lastNameField.setText(user.getLastName());
        }
    }
    /**
     * Adds the user if it is new, otherwise modifies it, then closes the window.
     */
    @FXML
    public void onSave() {
        try {
            if (user == null) {
                service.addUser(firstNameField.getText(), lastNameField.getText());
            } else {
                service.updateUser(user.getId(), firstNameField.getText(), lastNameField.getText());
            }
            dialogStage.close();
        } catch (ValidationException | ServiceException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(dialogStage, e.getMessage());
        }
    }
    /**
     * Closes the window without saving.
     */
    @FXML
    public void onCancel() {
        dialogStage.close();
    }
}
