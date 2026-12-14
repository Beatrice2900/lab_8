package controller;

import domain.entities.User;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.RepositoryException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import service.FriendRequestService;
import service.UserService;
import util.paging.Page;
import utils.observer.Observer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import service.RaportService;

/**
 * Controller of the main window. Shows the users in a paginated table and handles
 * adding, editing and deleting users and opening the friends window of a user.
 * It observes the user service and reloads the current page when the data changes.
 */
public class UserController implements Observer {

    @FXML private TableView<User> tableViewUsers;
    @FXML private TableColumn<User, Long> tableColumnId;
    @FXML private TableColumn<User, String> tableColumnFirstName;
    @FXML private TableColumn<User, String> tableColumnLastName;
    @FXML private Label labelPage;
    @FXML private Button buttonPrevious;
    @FXML private Button buttonNext;

    private final ObservableList<User> model = FXCollections.observableArrayList();
    private UserService userService;
    private FriendRequestService requestService;
    private int pageSize;
    private int pageNumber = 0;
    private int totalPages = 1;
    private RaportService raportService;

    /**
     * Binds the table columns to the properties of {@link User} and the table to its model.
     * Called by JavaFX after the FXML file is loaded.
     */
    @FXML
    public void initialize() {
        tableColumnId.setCellValueFactory(new PropertyValueFactory<>("id"));
        tableColumnFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        tableColumnLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        tableViewUsers.setItems(model);
    }

    /**
     * Gives the controller its services, registers it as observer and loads the first page.
     *
     * @param userService    the service of users
     * @param requestService the service of friend requests, passed to the friends window
     * @param pageSize       the number of users shown on one page
     */
    public void setServices(UserService userService, FriendRequestService requestService,RaportService raportService, int pageSize) {
        this.userService = userService;
        this.requestService = requestService;
        this.raportService = raportService;
        this.pageSize = pageSize;
        userService.addObserver(this);
        loadPage();
    }

    /**
     * Loads the current page of users into the table and updates the page label and the
     * Previous/Next buttons. Errors are shown in a dialog.
     */
    public void loadPage() {
        try{
            Page<User> page = userService.getUsersPage(pageNumber, pageSize);
            totalPages = Math.max(1, (page.getTotalNumberOfElements() + pageSize - 1) / pageSize);
            if(pageNumber >=totalPages){
                pageNumber = totalPages -1;
                page = userService.getUsersPage(pageNumber, pageSize);
            }
            List<User> users = new ArrayList<>();
            page.getElementsOnPage().forEach(users::add);
            model.setAll(users);
        }catch(RepositoryException | IllegalArgumentException | UnsupportedOperationException e){
            MessageAlert.error(tableViewUsers, "Error", e.getMessage());
        }
        labelPage.setText("Pagina " + (pageNumber + 1) + " din " + totalPages);
        buttonPrevious.setDisable(pageNumber == 0);
        buttonNext.setDisable(pageNumber >= totalPages - 1);
    }

    /**
     * Reloads the current page when the observed service notifies a change.
     */
    @Override
    public void update() {
        loadPage();
    }

    /**
     * Shows the previous page of users.
     */
    @FXML
    public void handlePrevious() {
        pageNumber--;
        loadPage();
    }

    /**
     * Shows the next page of users.
     */
    @FXML
    public void handleNext() {
        pageNumber++;
        loadPage();
    }

    /**
     * Deletes the selected user after the person confirms.
     * Shows an error if no user is selected.
     */
    @FXML
    public void handleDelete() {
        User selected = tableViewUsers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.error(tableViewUsers, "Delete user", "Please select a user first.");
            return;
        }
        String name = selected.getFirstName() + " " + selected.getLastName();
        if (MessageAlert.confirm(tableViewUsers, "Delete user", "Are you sure you want to delete " + name + "?")) {
            try {
                userService.removeUser(selected.getId());
            } catch (EntityNotFoundException | RepositoryException e) {
                MessageAlert.error(tableViewUsers, "Error", e.getMessage());
            }
        }
    }

    /**
     * Opens the form for adding a new user.
     */
    @FXML
    public void handleAdd() {
        openForm(null);
    }

    /**
     * Opens the form for editing the selected user.
     * Shows an error if no user is selected.
     */
    @FXML
    public void handleEdit() {
        User selected = tableViewUsers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.error(tableViewUsers, "Edit user", "Please select a user first.");
            return;
        }
        openForm(selected);
    }

    /**
     * Opens the friends window of the selected user.
     * Shows an error if no user is selected or the window cannot be loaded.
     */
    @FXML
    public void handleFriends() {
        User selected = tableViewUsers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.error(tableViewUsers, "Friends", "Please select a user first.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/friends-view.fxml"));
            Stage friendsStage = new Stage();
            friendsStage.setScene(new Scene(loader.load()));
            friendsStage.setTitle("Friends");

            FriendsController controller = loader.getController();
            controller.setServices(userService, requestService, selected, pageSize, friendsStage);

            friendsStage.show();
        } catch (IOException e) {
            MessageAlert.error(tableViewUsers, "Error", "Could not open the window: " + e.getMessage());
        }
    }

    /**
     * Opens the reports window of the selected user.
     * Shows an error if no user is selected or the window cannot be loaded.
     */
    @FXML
    public void handleReports() {
        User selected = tableViewUsers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.error(tableViewUsers, "Reports", "Please select a user first.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/reports-view.fxml"));
            Stage reportsStage = new Stage();
            reportsStage.setScene(new Scene(loader.load()));
            reportsStage.setTitle("Reports");

            ReportsController controller = loader.getController();
            controller.setService(raportService, selected);

            reportsStage.show();
        } catch (IOException e) {
            MessageAlert.error(tableViewUsers, "Error", "Could not open the window: " + e.getMessage());
        }
    }

    /**
     * Opens the add/edit form as a modal window.
     *
     * @param user the user to edit, or null to add a new user
     */
    private void openForm(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/user-form-view.fxml"));
            Stage formStage = new Stage();
            formStage.setScene(new Scene(loader.load()));
            formStage.setTitle(user == null ? "Add user" : "Edit user");
            formStage.initModality(Modality.APPLICATION_MODAL);

            UserFormController controller = loader.getController();
            controller.setService(userService, formStage, user);

            formStage.showAndWait();
        } catch (IOException e) {
            MessageAlert.error(tableViewUsers, "Error", "Could not open the window: " + e.getMessage());
        }
    }
}