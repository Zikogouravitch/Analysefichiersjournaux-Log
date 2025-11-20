package loganalyzer;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.concurrent.TimeUnit.HOURS;

public class LogAnalyzer {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        Path logDir = Paths.get("logexercice - proto\\logs");
        List<Path> files;
        try (Stream<Path> paths = Files.list(logDir)) {
            files = paths.filter(Files::isRegularFile).collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Erreur accès dossier logs : " + e.getMessage());
            return;
        }

        System.out.println("Traitement avec Threads simples...");

        List<LogEntry> allEntriesThread = Collections.synchronizedList(new ArrayList<>());
        List<Thread> threads = new ArrayList<>();
        List<LogEntry> allEntries = new CopyOnWriteArrayList<>();
        for (Path file:files) {
            LogFileThread task = new LogFileThread(file, allEntries);
            Thread t = new Thread(task);
            t.start();
            threads.add(t);
        }
        for (Thread thread:threads) {
            thread.join();
        }

        afficherStatistiques(allEntries);

        System.out.println("Traitement avec ExecutorService...");

        ExecutorService executor =
                Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

        List<LogEntry> allEntriesPool = new CopyOnWriteArrayList<>();
        for (Path file: files) {
            executor.submit(new LogFileThread(file, allEntriesPool));
        }
        executor.shutdown();
        executor.awaitTermination(1, HOURS);
        afficherStatistiques(allEntriesPool);

    }
    private static void afficherStatistiques(List<LogEntry> entries) {
        System.out.println("---- STATISTIQUES ----");
        System.out.println("Nombre total d'entrées : " + entries.size());

        long info = entries.stream().filter(e -> e.getLevel().equals("INFO")).count();
        long warn = entries.stream().filter(e -> e.getLevel().equals("WARN")).count();
        long error = entries.stream().filter(e -> e.getLevel().equals("ERROR")).count();

        System.out.println("INFO  : " + info);
        System.out.println("WARN  : " + warn);
        System.out.println("ERROR : " + error);

        // Logger le plus actif
        Map<String, Long> loggerCount = entries.stream()
                .collect(Collectors.groupingBy(LogEntry::getLogger, Collectors.counting()));
        loggerCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(e -> System.out.println("Logger le plus actif : " + e.getKey() + " avec " + e.getValue() + " logs"));
    }
}
