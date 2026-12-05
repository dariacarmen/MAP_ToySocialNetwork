package socialnetwork;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import socialnetwork.controller.MainController;
import socialnetwork.controller.MessageAlert;
import socialnetwork.domain.Utilizator;
import socialnetwork.domain.validators.CererePrietenieValidator;
import socialnetwork.domain.validators.PrietenieValidator;
import socialnetwork.domain.validators.UtilizatorValidator;
import socialnetwork.domain.validators.ValidationException;
import socialnetwork.domain.validators.Validator;
import socialnetwork.exceptions.RepositoryException;
import socialnetwork.repository.RepositoryFactory;
import socialnetwork.service.CerereService;
import socialnetwork.service.Service;

import java.io.IOException;
/**
 * Entry point of the JavaFX application.
 * <p>
 * It builds the layers from the bottom up: the validators, the repositories
 * (created by {@link RepositoryFactory} from the configuration file), the
 * services, then it loads the main window from {@code views/main-view.fxml}
 * and gives the services to its controller through a setter.
 */
public class StartApplication extends Application {
    /** The maximum length of a first name or of a last name. */
    public static final int MAX_NAME_LENGTH = 50;
    /**
     * Starts the application and shows the main window. If the configuration
     * is wrong or the database is not available, an error message is shown
     * and the application stops.
     * @param stage the main window, created by JavaFX
     * @throws IOException if the main view cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        Validator<Utilizator> maxLength = u -> {
            boolean ok = u.getFirstName().length() <= MAX_NAME_LENGTH
                    && u.getLastName().length() <= MAX_NAME_LENGTH;
            if (!ok) {
                throw new ValidationException("Numele si prenumele pot avea cel mult "
                        + MAX_NAME_LENGTH + " de caractere.");
            }
        };
        Validator<Utilizator> userValidator = new UtilizatorValidator().andThen(maxLength);
        try {
            RepositoryFactory factory = new RepositoryFactory(RepositoryFactory.DEFAULT_CONFIG_FILE);
            Service service = new Service(factory.createUtilizatorRepository(userValidator),
                    factory.createPrietenieRepository(new PrietenieValidator()));
            CerereService cerereService = new CerereService(
                    factory.createCererePrietenieRepository(new CererePrietenieValidator()), service);

            FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("views/main-view.fxml"));
            Scene scene = new Scene(loader.load(), 1000, 600);
            MainController controller = loader.getController();
            controller.setServices(service, cerereService, factory.getPageSize(), stage);

            stage.setTitle("Retea de socializare (" + factory.getType() + ")");
            stage.setScene(scene);
            stage.show();
        } catch (RepositoryException e) {
            MessageAlert.showErrorMessage(null, "Aplicatia nu poate porni. " + e.getMessage());
            Platform.exit();
        }
    }
    /**
     * Launches the JavaFX application.
     * @param args the command line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
