package lab5exercise1;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class GamePlayerController {
    private static final List<String> PROVINCES = List.of("AB", "BC", "MB",
            "NB", "NL", "NS", "NT", "NU", "ON", "PE", "QC", "SK", "YT");

    // Players Tab

    @FXML private ListView<Player> playerListView;
    @FXML private Label playerIdLabel;
    @FXML private TextField firstNameTextField;
    @FXML private TextField lastNameTextField;
    @FXML private TextField addressTextField;
    @FXML private TextField postalCodeTextField;
    @FXML private ComboBox<String> provinceComboBox;
    @FXML private TextField phoneNumberTextField;
    // Games Tab
    @FXML private ListView<Game> gameListView;
    @FXML private TextField gameTitleTextField;
    @FXML private ComboBox<Player> playPlayerComboBox;
    @FXML private ComboBox<Game> playGameComboBox;
    @FXML private DatePicker playingDatePicker;
    @FXML private TextField scoreTextField;
    //Reports Tab
    // ---------- Reports tab
    @FXML private ComboBox<Player> reportPlayerComboBox;
    @FXML private TableView<PlayerGameReport> reportTableView;
    @FXML private TableColumn<PlayerGameReport, Number> playerGameIdColumn;
    @FXML private TableColumn<PlayerGameReport, Number> playerIdColumn;
    @FXML private TableColumn<PlayerGameReport, String> playerNameColumn;
    @FXML private TableColumn<PlayerGameReport, String> gameTitleColumn;
    @FXML private TableColumn<PlayerGameReport, String> playingDateColumn;
    @FXML private TableColumn<PlayerGameReport, Number> scoreColumn;
    @FXML private Label reportSummaryLabel;


    private GamePlayerQueries queries;
    private final ObservableList<Player> playerList =
            FXCollections.observableArrayList();
    private final ObservableList<Game> gameList =
            FXCollections.observableArrayList();
    private final ObservableList<PlayerGameReport> reportList =
            FXCollections.observableArrayList();

    public void initialize() {
        try {
            queries = new GamePlayerQueries();
        }
        catch (SQLException sqlException) {
            displayAlert(Alert.AlertType.ERROR, "Database Error",
                    "Unable to open the database:\n" + sqlException.getMessage());
            Platform.exit();
            return;

        }

        playerListView.setItems(playerList);
        playPlayerComboBox.setItems(playerList);
        reportPlayerComboBox.setItems(playerList);
        gameListView.setItems(gameList);
        playGameComboBox.setItems(gameList);
        reportTableView.setItems(reportList);
        playerGameIdColumn.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<Number>(cell.getValue().playerGameId()));
        playerIdColumn.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<Number>(cell.getValue().playerId()));
        playerNameColumn.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(cell.getValue().playerName()));
        gameTitleColumn.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(cell.getValue().gameTitle()));
        playingDateColumn.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(cell.getValue().playingDate()));
        scoreColumn.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<Number>(cell.getValue().score()));

        provinceComboBox.getItems().setAll(PROVINCES);
        playingDatePicker.setValue(LocalDate.now());

        playerListView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> displayPlayer(newValue));
        loadPlayers();
        loadGames();
        displayPlayer(null);

    }

    private void displayAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void displayPlayer(Player player) {
        if (player != null) {
            playerIdLabel.setText(String.valueOf(player.playerId()));
            firstNameTextField.setText(player.firstName());
            lastNameTextField.setText(player.lastName());
            addressTextField.setText(player.address());
            postalCodeTextField.setText(player.postalCode());
            provinceComboBox.setValue(player.province());
            phoneNumberTextField.setText(player.phoneNumber());
        }
        else {
            playerIdLabel.setText("(new player)");
            firstNameTextField.clear();
            lastNameTextField.clear();
            addressTextField.clear();
            postalCodeTextField.clear();
            provinceComboBox.setValue(null);
            phoneNumberTextField.clear();
        }
    }


    private void loadPlayers() {
        try {
            playerList.setAll(queries.getAllPlayers());
        }
        catch (SQLException sqlException) {
            displayDatabaseError("load players", sqlException);
        }
    }

    private void displayDatabaseError(String action, SQLException exception) {
        exception.printStackTrace();
        displayAlert(Alert.AlertType.ERROR, "Database Error",
                "Unable to " + action + ".\n\n" + exception.getMessage());
    }

    @FXML
    void newPlayerButtonPressed(ActionEvent event) {
        playerListView.getSelectionModel().clearSelection();
        displayPlayer(null);
        firstNameTextField.requestFocus();
    }

    @FXML
    void addPlayerButtonPressed(ActionEvent event) {
        if (!validatePlayerForm()) {
            return;
        }


        try {
            int newId = queries.addPlayer(text(firstNameTextField),
                    text(lastNameTextField), text(addressTextField),
                    postalCode(), province(), text(phoneNumberTextField));

            loadPlayers();
            selectPlayer(newId);
            displayAlert(Alert.AlertType.INFORMATION, "Player Added",
                    "New player added with player_id " + newId + ".");
        } catch (SQLException sqlException) {
            displayDatabaseError("add the player", sqlException);
        }

    }

    @FXML
    void updatePlayerButtonPressed(ActionEvent event) {

        Player selected = playerListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            displayAlert(Alert.AlertType.WARNING, "No Player Selected",
                    "Select a player in the list before pressing Update.");
            return;
        }
        if (!validatePlayerForm()) {
            return;
        }

        Player updated = new Player(selected.playerId(),
                text(firstNameTextField), text(lastNameTextField),
                text(addressTextField), postalCode(), province(),
                text(phoneNumberTextField));

        try {
            int rows = queries.updatePlayer(updated);
            loadPlayers();
            selectPlayer(updated.playerId());

            if (rows == 1) {
                displayAlert(Alert.AlertType.INFORMATION, "Player Updated",
                        "Player " + updated.playerId() + " was updated.");
            }
            else {
                displayAlert(Alert.AlertType.ERROR, "Player Not Updated",
                        "No player with player_id " + updated.playerId() + " exists.");
            }
        }
        catch (SQLException sqlException) {
            displayDatabaseError("update the player", sqlException);
        }



    }

    private boolean validatePlayerForm() {
        StringBuilder errors = new StringBuilder();

        if (text(firstNameTextField).isEmpty()) {
            errors.append("- First name is required.\n");
        }
        if (text(lastNameTextField).isEmpty()) {
            errors.append("- Last name is required.\n");
        }
        String postal = postalCode();
        if (!postal.isEmpty() &&
                !postal.matches("[A-Z]\\d[A-Z] ?\\d[A-Z]\\d")) {
            errors.append("- Postal code must look like A1A 1A1.\n");
        }
        String phone = text(phoneNumberTextField);
        if (!phone.isEmpty() && !phone.matches("[\\d\\s()+-]{7,20}")) {
            errors.append("- Phone number may contain only digits, spaces, ( ) + -.\n");
        }

        if (errors.length() > 0) {
            displayAlert(Alert.AlertType.WARNING, "Please Correct the Form",
                    errors.toString());
            return false;
        }
        return true;
    }

    private void selectPlayer(int playerId) {
        for (Player player : playerList) {
            if (player.playerId() == playerId) {
                playerListView.getSelectionModel().select(player);
                playerListView.scrollTo(player);
                return;
            }
        }
    }

    //utility
    private static String text(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    // upper-cased postal code
    private String postalCode() {
        return text(postalCodeTextField).toUpperCase();
    }

    // province from the editable ComboBox (typed text or selected value)
    private String province() {
        String value = provinceComboBox.getEditor().getText();
        if (value == null || value.isBlank()) {
            value = provinceComboBox.getValue();
        }
        return value == null ? "" : value.trim().toUpperCase();
    }


    private void loadGames() {
        try {
            gameList.setAll(queries.getAllGames());
        }
        catch (SQLException sqlException) {
            displayDatabaseError("load games", sqlException);
        }
    }

    @FXML
    void addGameButtonPressed(ActionEvent event) {
        String title = text(gameTitleTextField);
        if (title.isEmpty()) {
            displayAlert(Alert.AlertType.WARNING, "Missing Title",
                    "Please enter a game title.");
            return;
        }

        try {
            int newId = queries.addGame(title);
            loadGames();
            gameTitleTextField.clear();
            displayAlert(Alert.AlertType.INFORMATION, "Game Added",
                    "\"" + title + "\" added with game_id " + newId + ".");
        }
        catch (SQLException sqlException) {
            if (sqlException.getMessage() != null &&
                    sqlException.getMessage().contains("UNIQUE")) {
                displayAlert(Alert.AlertType.WARNING, "Duplicate Game",
                        "A game titled \"" + title + "\" already exists.");
            }
            else {
                displayDatabaseError("add the game", sqlException);
            }
        }
    }

    // insert a PlayerAndGame row (player played a game on a date)
    @FXML
    void savePlayedGameButtonPressed(ActionEvent event) {
        Player player = playPlayerComboBox.getValue();
        Game game = playGameComboBox.getValue();
        LocalDate date = playingDatePicker.getValue();
        StringBuilder errors = new StringBuilder();
        int score = 0;

        if (player == null) {
            errors.append("- Select a player.\n");
        }
        if (game == null) {
            errors.append("- Select a game.\n");
        }
        if (date == null) {
            errors.append("- Choose a playing date.\n");
        }
        else if (date.isAfter(LocalDate.now())) {
            errors.append("- Playing date cannot be in the future.\n");
        }
        try {
            score = Integer.parseInt(text(scoreTextField));
            if (score < 0) {
                errors.append("- Score cannot be negative.\n");
            }
        }
        catch (NumberFormatException numberFormatException) {
            errors.append("- Score must be a whole number.\n");
        }

        if (errors.length() > 0) {
            displayAlert(Alert.AlertType.WARNING, "Please Correct the Form",
                    errors.toString());
            return;
        }

        try {
            queries.addPlayerAndGame(player.playerId(), game.gameId(), date, score);
            scoreTextField.clear();
            displayAlert(Alert.AlertType.INFORMATION, "Played Game Saved",
                    player.firstName() + " " + player.lastName() + " played " +
                            game.gameTitle() + " on " + date + " (score " + score + ").");
        }
        catch (SQLException sqlException) {
            displayDatabaseError("save the played game", sqlException);
        }
    }

    @FXML
    void showPlayerReportButtonPressed(ActionEvent event) {
        Player player = reportPlayerComboBox.getValue();
        if (player == null) {
            displayAlert(Alert.AlertType.WARNING, "No Player Selected",
                    "Select a player before pressing Show Report.");
            return;
        }

        try {
            reportList.setAll(queries.getReportForPlayer(player.playerId()));
            reportSummaryLabel.setText("Showing " + reportList.size()
                    + " played game(s) for " + player.firstName() + " "
                    + player.lastName() + ".");
        }
        catch (SQLException sqlException) {
            displayDatabaseError("load the player report", sqlException);
        }
    }

    @FXML
    void showAllReportButtonPressed(ActionEvent event) {
        try {
            reportList.setAll(queries.getReportForAllPlayers());
            reportSummaryLabel.setText("Showing " + reportList.size()
                    + " played game(s) for all players.");
        }
        catch (SQLException sqlException) {
            displayDatabaseError("load all player reports", sqlException);
        }
    }
}
