package loganalyzer;
import java.time.LocalDateTime;
public class LogEntry {
    private LocalDateTime dateTime;
    private String level;
    private String logger;
    private String message;

    public LogEntry(LocalDateTime dateTime, String level, String logger, String message) {
        this.dateTime = dateTime;
        this.level = level;
        this.logger = logger;
        this.message = message;
    }

    public LocalDateTime getDateTime() { return dateTime; }
    public String getLevel() { return level; }
    public String getLogger() { return logger; }
    public String getMessage() { return message; }

    @java.lang.Override
    public java.lang.String toString() {
        return "LogEntry{" +
                "dateTime=" + dateTime +
                ", level='" + level + '\'' +
                ", logger='" + logger + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}
