package com.dev.filewatcher.sshconnection;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/remote-watcher")
public class RemoteWatcherController {

    private Thread watcherThread;

    @PostMapping("/start")
    public ResponseEntity<String> startRemoteWatcher(@RequestBody RemoteWatcherRequest request) {
        if (watcherThread != null && watcherThread.isAlive()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Remote watcher is already running.");
        }
        watcherThread = new Thread(() -> {
            try {
                RemoteCsvFileWatcher watcher = new RemoteCsvFileWatcher(
                    request.getHost(),
                    request.getUser(),
                    request.getPassword(),
                    request.getDir()
                );
                watcher.startWatching();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        watcherThread.start();
        return ResponseEntity.ok("Remote watcher started.");
    }

    @PostMapping("/stop")
    public ResponseEntity<String> stopRemoteWatcher() {
        if (watcherThread != null && watcherThread.isAlive()) {
            watcherThread.interrupt();
            watcherThread = null;
            return ResponseEntity.ok("Remote watcher stopped.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No remote watcher is running.");
        }
    }
} 