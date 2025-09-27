package com.dev.filewatcher;

import com.dev.filewatcher.sshconnection.RemoteCsvFileWatcher;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Stream;
import com.dev.filewatcher.CsvFileWatcher;
import java.util.Arrays;

@SpringBootApplication
public class FilewatcherApplication {

	public static void main(String[] args) {
		SpringApplication.run(FilewatcherApplication.class, args);
	}

	@Bean
	public CommandLineRunner watchCsvFiles() {
		return args -> {
			// Add as many directories as you want to watch
			CsvFileWatcher watcher = new CsvFileWatcher(Arrays.asList(
				"C:/Users/pooya-pc/Downloads",
				"C:/Users/pooya-pc/Desktop/appsme" // Example, add more as needed
			));
			watcher.startWatching();
		};
	}

/*	@Bean
	public CommandLineRunner remoteWatcherRunner(@Autowired RemoteSshProperties sshProps) {
		return args -> {
			RemoteCsvFileWatcher remoteWatcher = new RemoteCsvFileWatcher(
				sshProps.getHost(),
				sshProps.getUser(),
				sshProps.getPassword(),
				sshProps.getDir()
			);
			new Thread(() -> {
				try {
					remoteWatcher.startWatching();
				} catch (Exception e) {
					e.printStackTrace();
				}
			}).start();
		};
	}*/


// ... other imports

}
