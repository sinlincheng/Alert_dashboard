package org.example.model;

public enum Severity {
    HIGH("High", "dot-red"),
    MEDIUM("Medium", "dot-yellow"),
    LOW("Low", "dot-green");

    private final String label;
    private final String dotClass;

    Severity(String label, String dotClass) {
        this.label = label;
        this.dotClass = dotClass;
    }

    public String getLabel() { return label; }
    public String getDotClass() { return dotClass; }

    /** Unknown text defaults to LOW. */
    public static Severity fromString(String text) {
        for (Severity s : values()) {
            if (s.label.equalsIgnoreCase(text.trim())) return s;
        }
        return LOW;
    }
}