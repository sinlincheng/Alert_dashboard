package org.example.service;

import org.example.model.Alert;
import org.example.model.Severity;
import org.example.util.CsvParser;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LogImportService {

    public List<Alert> importFile(File file) throws IOException {
        List<Alert> alerts = new ArrayList<>();
        for (String[] row : CsvParser.parse(file.toPath())) {
            if (row.length < 4) continue;   // skip malformed rows
            alerts.add(new Alert(row[0], row[1], row[2], Severity.fromString(row[3])));
        }
        return alerts;
    }
}