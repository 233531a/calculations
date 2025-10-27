package com.example.calculations.window;

import com.example.calculations.Database;
import com.example.calculations.Session;
import com.example.calculations.models.HistoryRecord;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

public class History {

    @FXML
    private TableView<HistoryRecord> historyTable;

    @FXML
    private TableColumn<HistoryRecord, Integer> colId;
    @FXML
    private TableColumn<HistoryRecord, String> colUsername;
    @FXML
    private TableColumn<HistoryRecord, String> colCalculator;
    @FXML
    private TableColumn<HistoryRecord, String> colInput;
    @FXML
    private TableColumn<HistoryRecord, String> colResult;
    @FXML
    private TableColumn<HistoryRecord, String> colDate;

    @FXML
    private ComboBox<String> calculatorTypeComboBox;

    private final ObservableList<HistoryRecord> historyData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colCalculator.setCellValueFactory(new PropertyValueFactory<>("calculator"));
        colInput.setCellValueFactory(new PropertyValueFactory<>("inputData"));
        colResult.setCellValueFactory(new PropertyValueFactory<>("result"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        calculatorTypeComboBox.getItems().addAll("Все", "Закон Ома", "Делитель напряжения");
        calculatorTypeComboBox.setValue("Все");

        loadHistory("Все");
    }

    @FXML
    public void applyFilter() {
        String selectedCalculator = calculatorTypeComboBox.getValue();
        loadHistory(selectedCalculator);
    }

    private void loadHistory(String calculatorFilter) {
        historyData.clear();
        try {
            ResultSet rs = Database.loadHistory(calculatorFilter);
            while (rs.next()) {
                HistoryRecord record = new HistoryRecord(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("calculator"),
                        rs.getString("input_data"),
                        rs.getString("result"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                );
                historyData.add(record);
            }
            historyTable.setItems(historyData);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
