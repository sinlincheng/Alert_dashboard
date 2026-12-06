package org.example.service;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.example.model.Alert;
import org.example.model.Severity;

import java.util.List;

public class AlertService {
    private final ObservableList<Alert> alerts = FXCollections.observableArrayList();

    public ObservableList<Alert> getAlerts() { return alerts; }

    public void addAll(List<Alert> newAlerts) { alerts.addAll(newAlerts); }

    public long count(Severity severity) {
        return alerts.stream().filter(a -> a.getSeverity() == severity).count();
    }
}