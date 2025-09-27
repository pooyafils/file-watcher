package com.dev.filewatcher.sshconnection;

import com.jcraft.jsch.Session;

public class RemoteCsvFileWatcher {
    private final SSHConnection sshConnection;
    private final String remoteDir;

    public RemoteCsvFileWatcher(String host, String user, String password, String remoteDir) {
        this.sshConnection = new SSHConnection(host, user, password);
        this.remoteDir = remoteDir;
    }

    public void startWatching() throws Exception {
        Session session = sshConnection.connect();
        try {
            // List existing CSV files
            System.out.println("Listing existing CSV files in " + remoteDir + " on remote server...");
            sshConnection.executeCommand(session, "ls " + remoteDir + "/*.csv 2>/dev/null");

            // Watch for new CSV files using inotifywait (Linux only)
            System.out.println("Watching for new CSV files in " + remoteDir + " on remote server...");
            String watchCmd = "inotifywait -m --format '%f' -e create --include \\'.csv$\\' " + remoteDir;
            sshConnection.executeCommand(session, watchCmd);
        } finally {
            session.disconnect();
        }
    }
} 