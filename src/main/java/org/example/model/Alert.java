package org.example.model;

public class Alert {
    private final String time;
    private final String sourceIp;
    private final String type;
    private final Severity severity;
    private Integer vtScore;   // filled later by the VirusTotal step
    private Integer vtTotal;

    public Alert(String time, String sourceIp, String type, Severity severity) {
        this.time = time;
        this.sourceIp = sourceIp;
        this.type = type;
        this.severity = severity;
    }

    public String getTime() { return time; }
    public String getSourceIp() { return sourceIp; }
    public String getType() { return type; }
    public Severity getSeverity() { return severity; }

    public void setVt(int score, int total) {
        this.vtScore = score;
        this.vtTotal = total;
    }

    public String getVt() {
        return vtScore == null ? "-" : vtScore + "/" + vtTotal;
    }
}