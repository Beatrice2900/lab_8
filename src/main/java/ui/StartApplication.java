package ui;

import controller.MessageAlert;
import controller.UserController;
import domain.entities.CererePrietenie;
import domain.entities.Friendship;
import domain.entities.Tuple;
import domain.entities.User;
import domain.exceptions.RepositoryException;
import domain.exceptions.ValidationException;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import domain.validators.Validator;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import repository.Repository;
import repository.RepositoryFactory;
import service.FriendRequestService;
import service.FriendshipService;
import service.RaportService;
import service.UserService;

import java.io.IOException;

public class StartApplication extends Application {

    private UserService userService;
    private FriendshipService friendshipService;
    private FriendRequestService friendRequestService;
    private RaportService raportService;

    @Override
    public void start(Stage stage) throws IOException {
        try {
            RepositoryFactory factory = new RepositoryFactory();
            createService(factory);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/user-view.fxml"));
            stage.setScene(new Scene(loader.load()));
            UserController controller = loader.getController();
            controller.setServices(userService, friendRequestService, raportService, factory.getPageSize());
            stage.setTitle("Social network");
            stage.show();
        } catch (RepositoryException e) {
            MessageAlert.error(null, "Startup error", e.getMessage());
        }
    }

    private void createService(RepositoryFactory factory) {
        Validator<User> minLength = user -> {
            if (user.getFirstName() != null && user.getFirstName().length() < 2) {
                throw new ValidationException("First name is too short");
            }
            if (user.getLastName() != null && user.getLastName().length() < 2) {
                throw new ValidationException("Last name is too short");
            }
        };

        Validator<User> userValidator = new UserValidator().andThen(minLength);
        Repository<Long, User> userRepo = factory.createUserRepository(userValidator);

        Repository<Tuple<Long, Long>, Friendship> friendshipRepo =
                factory.createFriendshipRepository(new FriendshipValidator(), userRepo);

        Repository<Long, CererePrietenie> requestRepo = factory.createFriendRequestRepository();

        this.userService = new UserService(userRepo, friendshipRepo);
        this.friendshipService = new FriendshipService(userRepo, friendshipRepo);
        this.friendRequestService = new FriendRequestService(userRepo, friendshipRepo, requestRepo, friendshipService);
        this.raportService = new RaportService(userRepo, friendshipRepo, requestRepo);
    }
}
