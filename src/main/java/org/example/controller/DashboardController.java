package org.example.controller;

import javafx.stage.FileChooser;
import org.example.model.Alert;
import org.example.service.AlertService;
import org.example.service.LogImportService;
import org.example.ui.DashboardView;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class DashboardController {
    private final DashboardView view;
    private final AlertService alertService;
    private final LogImportService importService = new LogImportService();

    public DashboardController(DashboardView view, AlertService alertService) {
        this.view = view;
        this.alertService = alertService;
        view.setOnImport(this::handleImport);
    }

    private void handleImport() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Import log file");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files", "*.csv"));
        File file = chooser.showOpenDialog(view.getScene().getWindow());
        if (file == null) return;   // user cancelled

        try {
            List<Alert> imported = importService.importFile(file);
            alertService.addAll(imported);
        } catch (IOException | RuntimeException e) {
            javafx.scene.control.Alert error = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR,
                    "Could not import file: " + e.getMessage());
            error.showAndWait();
        }
    }
}