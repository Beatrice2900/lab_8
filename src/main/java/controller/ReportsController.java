package controller;

import domain.entities.User;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.RepositoryException;
import domain.reports.FriendSuggestion;
import domain.reports.HistoryEntry;
import domain.reports.Statistics;
import domain.reports.UserStat;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import service.RaportService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller of the reports window. It has one tab for each report: history, top users,
 * friend suggestions and statistics. Every report is computed when its button is pressed.
 */
public class ReportsController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    private Label labelUser;


    @FXML
    private DatePicker datePickerFrom;
    @FXML
    private DatePicker datePickerTo;
    @FXML
    private TableView<HistoryEntry> tableViewHistory;
    @FXML
    private TableColumn<HistoryEntry, String> tableColumnHistoryDate;
    @FXML
    private TableColumn<HistoryEntry, String> tableColumnHistoryType;
    @FXML
    private TableColumn<HistoryEntry, String> tableColumnHistoryUser;
    @FXML
    private TableColumn<HistoryEntry, String> tableColumnHistoryStatus;

    @FXML
    private Spinner<Integer> spinnerTopN;
    @FXML
    private TableView<UserStat> tableViewTop;
    @FXML
    private TableColumn<UserStat, String> tableColumnTopPlace;
    @FXML
    private TableColumn<UserStat, String> tableColumnTopUser;
    @FXML
    private TableColumn<UserStat, String> tableColumnTopFriends;

    @FXML
    private TableView<FriendSuggestion> tableViewSuggestions;
    @FXML
    private TableColumn<FriendSuggestion, String> tableColumnSuggestionUser;
    @FXML
    private TableColumn<FriendSuggestion, String> tableColumnSuggestionCommon;

    @FXML
    private PieChart pieChartRequests;
    @FXML
    private BarChart<String, Number> barChartMonths;

    private final ObservableList<HistoryEntry> historyModel = FXCollections.observableArrayList();
    private final ObservableList<UserStat> topModel = FXCollections.observableArrayList();
    private final ObservableList<FriendSuggestion> suggestionsModel = FXCollections.observableArrayList();

    private RaportService raportService;
    private User currentUser;

    /**
     * Binds the columns of the tables to the fields of the report records.
     * Called by JavaFX after the FXML file is loaded.
     */
    @FXML
    public void initialize() {
        tableColumnHistoryDate.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().date().format(DATE_FORMAT)));
        tableColumnHistoryType.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().type().name()));
        tableColumnHistoryUser.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().otherUser().getFirstName() + " "
                        + c.getValue().otherUser().getLastName()));
        tableColumnHistoryStatus.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().status() == null ? "-" : c.getValue().status().name()));
        tableViewHistory.setItems(historyModel);

        tableColumnTopPlace.setCellValueFactory(
                c -> new SimpleStringProperty(String.valueOf(topModel.indexOf(c.getValue()) + 1)));
        tableColumnTopUser.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().user().getFirstName() + " "
                        + c.getValue().user().getLastName()));
        tableColumnTopFriends.setCellValueFactory(
                c -> new SimpleStringProperty(String.valueOf(c.getValue().nrPrieteni())));
        tableViewTop.setItems(topModel);

        tableColumnSuggestionUser.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().user().getFirstName() + " "
                        + c.getValue().user().getLastName()));
        tableColumnSuggestionCommon.setCellValueFactory(
                c -> new SimpleStringProperty(String.valueOf(c.getValue().commonFriends())));
        tableViewSuggestions.setItems(suggestionsModel);
    }

    /**
     * Gives the controller the service and the user whose reports are shown.
     *
     * @param raportService the service that computes the reports
     * @param currentUser   the user whose reports are shown
     */
    public void setService(RaportService raportService, User currentUser) {
        this.raportService = raportService;
        this.currentUser = currentUser;
        labelUser.setText("Reports for " + currentUser.getFirstName() + " " + currentUser.getLastName());
    }

    /**
     * Shows the history of the user for the selected period. A missing date, a wrong period or an
     * empty history is shown in a dialog.
     */
    @FXML
    public void handleShowHistory() {
        LocalDate from = datePickerFrom.getValue();
        LocalDate to = datePickerTo.getValue();
        if (from == null || to == null) {
            MessageAlert.error(datePickerFrom, "History", "Please select both dates.");
            return;
        }
        if (from.isAfter(to)) {
            MessageAlert.error(datePickerFrom, "History", "The start date must not be after the end date.");
            return;
        }
        try {
            List<HistoryEntry> history = raportService.getHistory(currentUser.getId(), from, to);
            historyModel.setAll(history);
            if (history.isEmpty()) {
                MessageAlert.info(datePickerFrom, "History", "There is no activity in the selected period.");
            }
        } catch (EntityNotFoundException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.error(datePickerFrom, "Error", e.getMessage());
        }
    }

    /**
     * Shows the top N users by number of friends. A wrong N or an empty report is shown in a dialog.
     */
    @FXML
    public void handleShowTop() {
        Integer n = spinnerTopN.getValue();
        if (n == null || n <= 0) {
            MessageAlert.error(tableViewTop, "Error", "N must be a positive number.");
            return;
        }
        try {
            List<UserStat> top = raportService.getTopUsers(n);
            topModel.setAll(top);
            if (top.isEmpty()) {
                MessageAlert.info(tableViewTop, "Top users", "There are no users.");
            }
        } catch (RepositoryException | IllegalArgumentException e) {
            MessageAlert.error(tableViewTop, "Error", e.getMessage());
        }
    }

    /**
     * Shows the friend suggestions of the user. An empty report is shown in a dialog.
     */
    @FXML
    public void handleShowSuggestions() {
        try {
            List<FriendSuggestion> suggestions = raportService.getSuggestions(currentUser.getId());
            suggestionsModel.setAll(suggestions);
            if (suggestions.isEmpty()) {
                MessageAlert.info(tableViewSuggestions, "Suggestions",
                        "There are no friend suggestions for this user.");
            }
        } catch (EntityNotFoundException | RepositoryException e) {
            MessageAlert.error(tableViewSuggestions, "Error", e.getMessage());
        }
    }

    /**
     * Shows the statistics of the user: the requests by status in a pie chart and the new
     * friendships by month in a bar chart. A user without activity is shown in a dialog.
     */
    @FXML
    public void handleShowStatistics() {
        try {
            Statistics statistics = raportService.getStatistics(currentUser.getId());

            pieChartRequests.setData(FXCollections.observableArrayList(
                    statistics.requestsPerStatus().stream()
                            .map(s -> new PieChart.Data(s.status().name() + " (" + s.count() + ")", s.count()))
                            .collect(Collectors.toList())));

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.getData().addAll(statistics.friendshipsPerMonth().stream()
                    .map(m -> new XYChart.Data<String, Number>(m.month().toString(), m.count()))
                    .collect(Collectors.toList()));
            barChartMonths.getData().setAll(series);

            boolean noRequests = statistics.requestsPerStatus().stream().allMatch(s -> s.count() == 0);
            if (noRequests && statistics.friendshipsPerMonth().isEmpty()) {
                MessageAlert.info(pieChartRequests, "Statistics", "There is no activity for this user.");
            }
        } catch (EntityNotFoundException | RepositoryException e) {
            MessageAlert.error(pieChartRequests, "Error", e.getMessage());
        }
    }
}