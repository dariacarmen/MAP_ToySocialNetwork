package socialnetwork.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import socialnetwork.domain.CererePrietenie;
import socialnetwork.domain.StatusCerere;
import socialnetwork.domain.Utilizator;
import socialnetwork.domain.validators.ValidationException;
import socialnetwork.exceptions.RepositoryException;
import socialnetwork.exceptions.ServiceException;
import socialnetwork.service.CerereService;
import socialnetwork.service.Service;
import socialnetwork.util.paging.Page;
import socialnetwork.utils.events.ChangeEvent;
import socialnetwork.utils.observer.Observer;
import java.io.IOException;
import java.time.LocalDateTime;
/**
 * Controller of the main window (main-view.fxml).
 * <p>
 * Left: the users, page by page, with add / modify / delete.
 * Right: the selected user (the current user), his friends page by page,
 * the requests he received, and sending a new request.
 * <p>
 * It is an Observer of both services: after every change it reloads the data.
 * It calls only the services.
 */
public class MainController implements Observer<ChangeEvent> {

    @FXML
    private TableView<Utilizator> usersTable;
    @FXML
    private TableColumn<Utilizator, Long> idCol;
    @FXML
    private TableColumn<Utilizator, String> firstNameCol;
    @FXML
    private TableColumn<Utilizator, String> lastNameCol;
    @FXML
    private Label usersPageLabel;

    @FXML
    private Label currentUserLabel;
    @FXML
    //private ListView<Utilizator> friendsList;
    private ListView<String> friendsList;
    @FXML
    private Label friendsPageLabel;

    @FXML
    private TableView<CererePrietenie> requestsTable;
    @FXML
    private TableColumn<CererePrietenie, Long> fromCol;
    @FXML
    private TableColumn<CererePrietenie, StatusCerere> statusCol;
    @FXML
    private TableColumn<CererePrietenie, LocalDateTime> dateCol;

    @FXML
    private ComboBox<Utilizator> receiverCombo;

    private final ObservableList<Utilizator> users = FXCollections.observableArrayList();
    //private final ObservableList<Utilizator> friends = FXCollections.observableArrayList();
    private final ObservableList<String> friends = FXCollections.observableArrayList();
    private final ObservableList<CererePrietenie> requests = FXCollections.observableArrayList();
    private final ObservableList<Utilizator> allUsers = FXCollections.observableArrayList();

    private Service service;
    private CerereService cerereService;
    private Stage stage;
    private int pageSize;
    private int usersPage = 0;
    private int friendsPage = 0;
    private Utilizator currentUser;
    /**
     * Connects the columns and the lists; called automatically by FXMLLoader.
     */
    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        usersTable.setItems(users);

        fromCol.setCellValueFactory(new PropertyValueFactory<>("from"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        requestsTable.setItems(requests);

        friendsList.setItems(friends);
        receiverCombo.setItems(allUsers);

        // the user selected in the table becomes the current user
        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldUser, newUser) -> {
            if (newUser != null) {
                currentUser = newUser;
                friendsPage = 0;
                loadCurrentUser();
            }
        });
    }
    /**
     * Gives the controller the services (called from StartApplication) and
     * registers it as an observer.
     * @param service       the service of users and friendships
     * @param cerereService the service of friend requests
     * @param pageSize      the number of elements on a page
     * @param stage         the main window
     */
    public void setServices(Service service, CerereService cerereService, int pageSize, Stage stage) {
        this.service = service;
        this.cerereService = cerereService;
        this.pageSize = pageSize;
        this.stage = stage;
        service.addObserver(this);
        cerereService.addObserver(this);
        loadUsers();
    }
    /**
     * Called by the services after every change.
     * @param event the change
     */
    @Override
    public void update(ChangeEvent event) {
        try {
            loadUsers();
            if (currentUser != null) {
                // read the current user again (he may have been modified or deleted)
                currentUser = service.findUser(currentUser.getId()).orElse(null);
            }
            loadCurrentUser();
        } catch (RepositoryException | ServiceException e) {
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }
    /**
     * Loads the current page of users and shows "Pagina x din y".
     */
    private void loadUsers() {
        Page<Utilizator> page = service.getUsersOnPage(usersPage, pageSize);
        long pages = page.getNumberOfPages(pageSize);
        if (usersPage >= pages) {          // e.g. the last user of the last page was deleted
            usersPage = (int) pages - 1;
            page = service.getUsersOnPage(usersPage, pageSize);
        }
        users.setAll(page.getElementsOnPage());
        usersPageLabel.setText("Pagina " + (usersPage + 1) + " din " + pages);
        allUsers.setAll(service.getAllUsers());
    }
    /**
     * Loads the friends (current page) and the received requests of the current user.
     */
    private void loadCurrentUser() {
        if (currentUser == null) {
            currentUserLabel.setText("Selecteaza un utilizator din tabel");
            friends.clear();
            requests.clear();
            friendsPageLabel.setText("");
            return;
        }
        currentUserLabel.setText("Utilizator curent: " + currentUser.getFirstName() + " " + currentUser.getLastName());
        Page<Utilizator> page = service.getFriendsOnPage(currentUser.getId(), friendsPage, pageSize);
        long pages = page.getNumberOfPages(pageSize);
        //friends.setAll(page.getElementsOnPage());
        friends.setAll(page.getElementsOnPage().stream()
                .map(u -> u.getId() + " | " + u.getFirstName() + " " + u.getLastName())
                .toList());
        friendsPageLabel.setText("Pagina " + (friendsPage + 1) + " din " + pages);
        requests.setAll(cerereService.getReceivedRequests(currentUser.getId()));
    }
    /** Shows the previous page of users. */
    @FXML
    public void onPrevUsers() {
        if (usersPage > 0) {
            usersPage--;
            loadUsers();
        }
    }
    /** Shows the next page of users. */
    @FXML
    public void onNextUsers() {
        if (usersPage + 1 < service.getUsersOnPage(usersPage, pageSize).getNumberOfPages(pageSize)) {
            usersPage++;
            loadUsers();
        }
    }
    /** Shows the previous page of friends. */
    @FXML
    public void onPrevFriends() {
        if (currentUser != null && friendsPage > 0) {
            friendsPage--;
            loadCurrentUser();
        }
    }
    /** Shows the next page of friends. */
    @FXML
    public void onNextFriends() {
        if (currentUser != null && friendsPage + 1 < service.getFriendsOnPage(currentUser.getId(), friendsPage,
                pageSize).getNumberOfPages(pageSize)) {
            friendsPage++;
            loadCurrentUser();
        }
    }
    /** Opens the window for adding a user. */
    @FXML
    public void onAdd() {
        showEditWindow(null);
    }
    /** Opens the window for modifying the selected user. */
    @FXML
    public void onEdit() {
        Utilizator selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showErrorMessage(stage, "Selecteaza un utilizator din tabel.");
            return;
        }
        showEditWindow(selected);
    }
    /** Deletes the selected user, after confirmation. */
    @FXML
    public void onDelete() {
        Utilizator selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showErrorMessage(stage, "Selecteaza un utilizator din tabel.");
            return;
        }
        if (MessageAlert.confirm(stage, "Stergi utilizatorul " + selected.getFirstName() + " "
                + selected.getLastName() + "?")) {
            try {
                service.removeUser(selected.getId());
            } catch (ServiceException | RepositoryException | IllegalArgumentException e) {
                MessageAlert.showErrorMessage(stage, e.getMessage());
            }
        }
    }
    /** Sends a request from the current user to the user chosen in the combo box. */
    @FXML
    public void onSendRequest() {
        Utilizator receiver = receiverCombo.getValue();
        if (currentUser == null || receiver == null) {
            MessageAlert.showErrorMessage(stage, "Selecteaza utilizatorul curent si destinatarul.");
            return;
        }
        try {
            cerereService.sendRequest(currentUser.getId(), receiver.getId());
            MessageAlert.showMessage(stage, "Cerere trimisa (PENDING).");
        } catch (ValidationException | ServiceException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }
    /** Accepts the selected request. */
    @FXML
    public void onAccept() {
        respond(true);
    }
    /** Rejects the selected request. */
    @FXML
    public void onReject() {
        respond(false);
    }
    /**
     * Answers the selected request in the name of the current user.
     * @param accept {@code true} to accept, {@code false} to reject
     */
    private void respond(boolean accept) {
        CererePrietenie selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showErrorMessage(stage, "Selecteaza o cerere.");
            return;
        }
        try {
            cerereService.respond(selected.getId(), currentUser.getId(), accept);
        } catch (ServiceException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }
    /**
     * Opens the separate window for adding (user = null) or modifying a user.
     * @param user the user to modify, or {@code null} for a new user
     */
    private void showEditWindow(Utilizator user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/socialnetwork/views/edit-user-view.fxml"));
            Parent root = loader.load();
            Stage dialog = new Stage();
            dialog.setTitle(user == null ? "Adauga utilizator" : "Modifica utilizator");
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.initOwner(stage);
            dialog.setScene(new Scene(root));

            EditUserController controller = loader.getController();
            controller.setService(service, dialog, user);
            dialog.showAndWait();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(stage, "Nu pot deschide fereastra: " + e.getMessage());
        }
    }
}