package org.example.ui;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import org.example.model.Alert;
import org.example.model.Severity;
import org.example.service.AlertService;

public class DashboardView extends BorderPane {

    private final AlertService alertService;
    private final FilteredList<Alert> filteredAlerts;
    private final Label iocLabel = new Label("IOC: -");
    private final Label vtLabel = new Label("VT score: -");
    private final Label totalCount = new Label("0");
    private final Label highCount = new Label("0");
    private final Label mediumCount = new Label("0");
    private final Label lowCount = new Label("0");
    private final Button importButton = navButton("Import logs");

    public DashboardView(AlertService alertService) {
        this.alertService = alertService;
        this.filteredAlerts = new FilteredList<>(alertService.getAlerts(), a -> true);
        getStyleClass().add("app-root");
        setPadding(new Insets(24));

        TableView<Alert> table = buildTable();
        VBox details = buildDetailsPanel();

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldRow, newRow) -> {
            iocLabel.setText(newRow == null ? "IOC: -" : "IOC: " + newRow.getSourceIp());
            vtLabel.setText(newRow == null ? "VT score: -" : "VT score: " + newRow.getVt());
        });

        // Cards always show totals for ALL alerts
        alertService.getAlerts().addListener((ListChangeListener<Alert>) c -> refreshCards());

        // Keep a row selected whenever the visible list changes (import or filter)
        filteredAlerts.addListener((ListChangeListener<Alert>) c -> {
            if (table.getSelectionModel().isEmpty()) table.getSelectionModel().selectFirst();
        });

        HBox body = new HBox(12, table, details);
        HBox.setHgrow(table, Priority.ALWAYS);

        VBox content = new VBox(12, buildCards(), buildFilters(), body);
        VBox.setVgrow(body, Priority.ALWAYS);

        HBox panel = new HBox(14, buildSidebar(), content);
        panel.getStyleClass().add("main-panel");
        panel.setPadding(new Insets(14));
        HBox.setHgrow(content, Priority.ALWAYS);

        setCenter(panel);
    }

    public void setOnImport(Runnable action) {
        importButton.setOnAction(e -> action.run());
    }

    private void refreshCards() {
        totalCount.setText(String.valueOf(alertService.getAlerts().size()));
        highCount.setText(String.valueOf(alertService.count(Severity.HIGH)));
        mediumCount.setText(String.valueOf(alertService.count(Severity.MEDIUM)));
        lowCount.setText(String.valueOf(alertService.count(Severity.LOW)));
    }

    // ---------- 1. Sidebar ----------
    private VBox buildSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPrefWidth(130);
        sidebar.setMinWidth(130);
        sidebar.setPadding(new Insets(4, 0, 0, 0));

        Button dashboard = navButton("Dashboard");
        dashboard.getStyleClass().add("nav-active");

        sidebar.getChildren().addAll(dashboard, importButton, navButton("Alerts"),
                navButton("IOC lookup"), navButton("Export"));
        return sidebar;
    }

    private static Button navButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.getStyleClass().add("nav-button");
        return button;
    }

    // ---------- 2. Summary cards ----------
    private HBox buildCards() {
        return new HBox(12,
                card("Total alerts", totalCount, "card-total"),
                card("High", highCount, "card-high"),
                card("Medium", mediumCount, "card-medium"),
                card("Low", lowCount, "card-low"));
    }

    private VBox card(String title, Label countLabel, String styleClass) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title");
        countLabel.getStyleClass().add("card-count");

        VBox card = new VBox(4, titleLabel, countLabel);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPrefHeight(70);
        card.getStyleClass().addAll("card", styleClass);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    // ---------- 3. Search and filters ----------
    private HBox buildFilters() {
        TextField search = new TextField();
        search.setPromptText("Search IP or IOC");
        search.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(search, Priority.ALWAYS);

        ComboBox<String> priority = new ComboBox<>();
        priority.getItems().addAll("All", "High", "Medium", "Low");
        priority.setValue("All");
        priority.setPrefWidth(160);
        priority.valueProperty().addListener((obs, oldVal, selected) ->
                filteredAlerts.setPredicate(alert ->
                        selected == null
                                || selected.equals("All")
                                || alert.getSeverity().getLabel().equalsIgnoreCase(selected)));

        ComboBox<String> status = new ComboBox<>();
        status.setPromptText("Status");
        status.getItems().addAll("All", "New", "In review", "Closed", "Escalated");
        status.setPrefWidth(160);

        return new HBox(12, search, priority, status);
    }

    // ---------- 4 and 5. Alert table ----------
    private TableView<Alert> buildTable() {
        TableView<Alert> table = new TableView<>(filteredAlerts);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(40);
        table.setPlaceholder(new Label("No alerts to show"));

        TableColumn<Alert, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getTime()));

        TableColumn<Alert, String> ipCol = new TableColumn<>("Source IP");
        ipCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getSourceIp()));

        TableColumn<Alert, String> typeCol = new TableColumn<>("Alert type");
        typeCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getType()));

        TableColumn<Alert, String> vtCol = new TableColumn<>("VT");
        vtCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getVt()));

        TableColumn<Alert, Severity> levelCol = new TableColumn<>("Priority");
        levelCol.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getSeverity()));
        levelCol.setCellFactory(col -> new LevelCell());

        table.getColumns().addAll(timeCol, ipCol, typeCol, vtCol, levelCol);
        return table;
    }

    // ---------- 6 and 7. Details panel and action buttons ----------
    private VBox buildDetailsPanel() {
        VBox panel = new VBox(8);
        panel.setPrefWidth(230);
        panel.setMinWidth(230);
        panel.setPadding(new Insets(12));
        panel.getStyleClass().add("details-panel");

        Label title = new Label("Alert details");
        title.getStyleClass().add("details-title");

        StackPane rawLog = new StackPane(new Label("Raw log excerpt"));
        rawLog.setPrefHeight(80);
        rawLog.getStyleClass().add("raw-log");

        Button truePositive = actionButton("True positive");
        Button falsePositive = actionButton("False positive");
        Button escalate = actionButton("Escalate to L2");
        escalate.getStyleClass().add("escalate-button");

        panel.getChildren().addAll(title, iocLabel, vtLabel, rawLog, truePositive, falsePositive, escalate);
        return panel;
    }

    private Button actionButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.getStyleClass().add("action-button");
        return button;
    }

    /** Coloured dot plus text label, so colour is never the only signal. */
    private static class LevelCell extends TableCell<Alert, Severity> {
        @Override
        protected void updateItem(Severity item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
                return;
            }
            Circle dot = new Circle(5);
            dot.getStyleClass().addAll("priority-dot", item.getDotClass());
            HBox box = new HBox(8, dot, new Label(item.getLabel()));
            box.setAlignment(Pos.CENTER_LEFT);
            setGraphic(box);
        }
    }
}