package com.dev.filewatcher;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Stream;
@Service
public class CsvFileWatcher {
    private final List<String> dirPaths;

    public CsvFileWatcher(List<String> dirPaths) {
        this.dirPaths = dirPaths;
    }

    public void startWatching() throws IOException {
        Map<WatchKey, Path> keyDirectoryMap = new HashMap<>();
        WatchService watchService = FileSystems.getDefault().newWatchService();

        // Print all existing CSV files and register each directory
        for (String dirPath : dirPaths) {
            Path path = Paths.get(dirPath);
            // Print all existing CSV files
            try (Stream<Path> files = Files.list(path)) {
                files.filter(p -> p.toString().toLowerCase().endsWith(".csv"))
                        .forEach(p -> System.out.println("Found CSV file in " + dirPath + ": " + p.getFileName()));
            }
            // Register directory for watching
            WatchKey key = path.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);
            keyDirectoryMap.put(key, path);
            System.out.println("Watching for new CSV files in: " + dirPath);
        }

        // Watch for new CSV files in all directories
        while (true) {
            WatchKey key;
            try {
                key = watchService.take();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }
            Path dir = keyDirectoryMap.get(key);
            if (dir == null) {
                continue;
            }
            for (WatchEvent<?> event : key.pollEvents()) {
                WatchEvent.Kind<?> kind = event.kind();
                if (kind == StandardWatchEventKinds.OVERFLOW) {
                    continue;
                }
                WatchEvent<Path> ev = (WatchEvent<Path>) event;
                Path fileName = ev.context();
                if (fileName.toString().toLowerCase().endsWith(".csv")) {
                    System.out.println("New CSV file detected in " + dir + ": " + fileName);
                }
            }
            boolean valid = key.reset();
            if (!valid) {
                keyDirectoryMap.remove(key);
                if (keyDirectoryMap.isEmpty()) {
                    break;
                }
            }
        }
    }
} 