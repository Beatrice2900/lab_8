package controller;

import controller.MessageAlert;
import domain.entities.User;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.RepositoryException;
import domain.exceptions.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import service.UserService;



public class UserFormController {
    @FXML private TextField textFieldFirstName;
    @FXML private TextField textFieldLastName;

    private UserService userService;
    private Stage stage;
    private User user;

    /**
     * Gives the controller what it needs and fills the fields when editing.
     *
     * @param userService the user service
     * @param stage       the window of this form
     * @param user        the user to edit, or null when adding a new user
     */
    public void setService(UserService userService, Stage stage, User user) {
        this.userService = userService;
        this.stage = stage;
        this.user = user;
        if (user != null) {
            textFieldFirstName.setText(user.getFirstName());
            textFieldLastName.setText(user.getLastName());
        }
    }


    /**
     * Adds a new user or updates the edited one, then closes the window.
     * If something is wrong, an error dialog is shown and the window stays open.
     */
    @FXML
    public void handleSave() {
        String firstName = textFieldFirstName.getText().trim();
        String lastName = textFieldLastName.getText().trim();
        try {
            if (user == null) {
                userService.addUser(firstName, lastName);
            } else {
                userService.updateUser(user.getId(), firstName, lastName);
            }
            stage.close();
        } catch (ValidationException | EntityNotFoundException | RepositoryException
                 | IllegalArgumentException e) {
            MessageAlert.error(textFieldFirstName, "Error", e.getMessage());
        }
    }

    /**
     * Closes the window without saving.
     */
    @FXML
    public void handleCancel() {
        stage.close();
    }
}
