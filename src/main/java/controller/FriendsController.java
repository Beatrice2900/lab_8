package controller;

import domain.entities.CererePrietenie;
import domain.entities.User;
import domain.exceptions.DuplicateEntityException;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.RepositoryException;
import domain.exceptions.ValidationException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import service.FriendRequestService;
import service.UserService;
import util.paging.Page;
import utils.observer.Observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller of the window that shows the friends and the received friend requests
 * of one user and allows sending, accepting and rejecting friend requests.
 */
public class FriendsController implements Observer {
    @FXML
    private Label labelUser;
    @FXML
    private TableView<User> tableViewFriends;
    @FXML
    private TableColumn<User, Long> tableColumnFriendId;
    @FXML
    private TableColumn<User, String> tableColumnFriendFirstName;
    @FXML
    private TableColumn<User, String> tableColumnFriendLastName;
    @FXML
    private Label labelFriendsPage;
    @FXML
    private Button buttonPreviousFriends;
    @FXML
    private Button buttonNextFriends;
    @FXML
    private TableView<CererePrietenie> tableViewRequests;
    @FXML
    private TableColumn<CererePrietenie, Long> tableColumnRequestFrom;
    @FXML
    private TableColumn<CererePrietenie, Object> tableColumnRequestDate;
    @FXML
    private TableColumn<CererePrietenie, Object> tableColumnRequestStatus;
    @FXML
    private ComboBox<User> comboBoxUsers;

    private final ObservableList<User> friendsModel = FXCollections.observableArrayList();
    private final ObservableList<CererePrietenie> requestsModel = FXCollections.observableArrayList();

    private UserService userService;
    private FriendRequestService requestService;
    private User currentUser;
    private int pageSize;
    private int pageNumber = 0;
    private int totalPages = 1;

    /**
     * Binds the table columns to the properties of the entities.
     */
    @FXML
    public void initialize() {
        tableColumnFriendId.setCellValueFactory(new PropertyValueFactory<>("id"));
        tableColumnFriendFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        tableColumnFriendLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        tableViewFriends.setItems(friendsModel);

        tableColumnRequestFrom.setCellValueFactory(new PropertyValueFactory<>("from"));
        tableColumnRequestDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        tableColumnRequestStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        tableViewRequests.setItems(requestsModel);
    }

    /**
     * Gives the controller the services and the user whose window is shown.
     * Registers the controller as observer of both services and loads the data.
     * The observers are removed when the window is closed.
     *
     * @param userService    the service of users
     * @param requestService the service of friend requests
     * @param currentUser    the user whose friends and requests are shown
     * @param pageSize       the number of friends shown on one page
     * @param stage          the stage of this window
     */
    public void setServices(UserService userService, FriendRequestService requestService,
                            User currentUser, int pageSize, Stage stage) {
        this.userService = userService;
        this.requestService = requestService;
        this.currentUser = currentUser;
        this.pageSize = pageSize;

        userService.addObserver(this);
        requestService.addObserver(this);
        stage.setOnHidden(e -> {
            userService.removeObserver(this);
            requestService.removeObserver(this);
        });

        labelUser.setText("Friends of " + currentUser.getFirstName() + " " + currentUser.getLastName());
        loadUsersCombo();
        update();
    }

    /**
     * Reloads the friends and the received requests.
     */
    @Override
    public void update() {
        loadFriends();
        loadRequests();
    }

    private void loadFriends() {
        try {
            Page<User> page = userService.getFriendsPage(currentUser.getId(), pageNumber, pageSize);
            totalPages = Math.max(1, (page.getTotalNumberOfElements() + pageSize - 1) / pageSize);
            if (pageNumber >= totalPages) {
                pageNumber = totalPages - 1;
                page = userService.getFriendsPage(currentUser.getId(), pageNumber, pageSize);
            }
            List<User> friends = new ArrayList<>();
            page.getElementsOnPage().forEach(friends::add);
            friendsModel.setAll(friends);
        } catch (EntityNotFoundException | RepositoryException | IllegalArgumentException
                 | UnsupportedOperationException e) {
            MessageAlert.error(tableViewFriends, "Error", e.getMessage());
        }
        labelFriendsPage.setText("Pagina " + (pageNumber + 1) + " din " + totalPages);
        buttonPreviousFriends.setDisable(pageNumber == 0);
        buttonNextFriends.setDisable(pageNumber >= totalPages - 1);
    }

    private void loadRequests() {
        try {
            requestsModel.setAll(requestService.getReceivedRequests(currentUser.getId()));
        } catch (EntityNotFoundException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.error(tableViewRequests, "Error", e.getMessage());
        }
    }

    private void loadUsersCombo() {
        try {
            List<User> others = new ArrayList<>();
            for (User u : userService.getAllUsers()) {
                if (!u.getId().equals(currentUser.getId())) {
                    others.add(u);
                }
            }
            comboBoxUsers.setItems(FXCollections.observableArrayList(others));
        } catch (RepositoryException e) {
            MessageAlert.error(comboBoxUsers, "Error", e.getMessage());
        }
    }

    @FXML
    private void handlePreviousFriends() {
        if (pageNumber > 0) {
            pageNumber--;
            loadFriends();
        }
    }

    @FXML
    private void handleNextFriends() {
        if (pageNumber < totalPages - 1) {
            pageNumber++;
            loadFriends();
        }
    }

    @FXML
    private void handleSend() {
        User receiver = comboBoxUsers.getSelectionModel().getSelectedItem();
        if (receiver == null) {
            MessageAlert.error(comboBoxUsers, "Error", "Select the user who receives the request");
            return;
        }
        try {
            requestService.sendRequest(currentUser.getId(), receiver.getId());
            MessageAlert.info(comboBoxUsers, "Request sent",
                    "Friend request sent to " + receiver.getFirstName() + " " + receiver.getLastName());
        } catch (ValidationException | DuplicateEntityException | EntityNotFoundException
                 | RepositoryException | IllegalArgumentException e) {
            MessageAlert.error(comboBoxUsers, "Error", e.getMessage());
        }
    }

    @FXML
    private void handleAccept() {
        CererePrietenie selected = tableViewRequests.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.error(tableViewRequests, "Error", "Select a request first");
            return;
        }
        try {
            requestService.approveRequest(selected.getId(), currentUser.getId());
        } catch (ValidationException | DuplicateEntityException | EntityNotFoundException
                 | RepositoryException | IllegalArgumentException e) {
            MessageAlert.error(tableViewRequests, "Error", e.getMessage());
        }
    }

    @FXML
    private void handleReject() {
        CererePrietenie selected = tableViewRequests.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.error(tableViewRequests, "Error", "Select a request first");
            return;
        }
        try {
            requestService.rejectRequest(selected.getId(), currentUser.getId());
        } catch (ValidationException | EntityNotFoundException
                 | RepositoryException | IllegalArgumentException e) {
            MessageAlert.error(tableViewRequests, "Error", e.getMessage());
        }
    }
}
