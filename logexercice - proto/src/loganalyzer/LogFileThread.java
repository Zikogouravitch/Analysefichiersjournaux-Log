package loganalyzer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.toList;
public class LogFileThread implements  Runnable {
    private final Path file;
    private final List<LogEntry> globalLogList;

    public LogFileThread(Path file, List<LogEntry> globalLogList) {
        this.file = file;
        this.globalLogList = globalLogList;
    }

    @Override
    public void run() {
        List<LogEntry> local = null;
        try {
            local = Files.lines(file)
                    .map(LogParser::parseLogLine)
                    .filter(Objects::nonNull)
                    .collect(toList());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        globalLogList.addAll(local);
    }
}
