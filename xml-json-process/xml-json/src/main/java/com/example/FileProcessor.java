package com.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileProcessor {
    private static final Logger logger = LoggerFactory.getLogger(FileProcessor.class);
    private static final int BATCH_SIZE = 100;
    private static final String STATE_FILE = "processor_state.properties";
    private static final Properties state = new Properties();
    private static final Pattern FILENAME_PATTERN = Pattern.compile("(\\w+)-(\\d{4}-\\d{2}-\\d{2})\\.log");

    private boolean running = true;

    public void start() {
        loadState();
        logger.info("File Processor started");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            running = false;
            saveState();
            logger.info("File Processor stopped");
        }));

        while (running) {
            try {
                processFiles();
                Thread.sleep(5000); // Проверяем каждые 5 секунд
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                logger.error("Error during file processing", e);
            }
        }

        saveState();
    }

    private void loadState() {
        try (InputStream input = new FileInputStream(STATE_FILE)) {
            state.load(input);
            logger.info("Loaded processor state");
        } catch (IOException e) {
            logger.info("No state file found, starting fresh");
        }
    }

    private void saveState() {
        try (OutputStream output = new FileOutputStream(STATE_FILE)) {
            state.store(output, "File Processor State");
            logger.debug("Saved processor state");
        } catch (IOException e) {
            logger.error("Failed to save state", e);
        }
    }

    private void processFiles() throws IOException {
        Files.list(Paths.get("."))
                .filter(path -> Files.isRegularFile(path))
                .filter(path -> path.toString().matches(".*\\w+-\\d{4}-\\d{2}-\\d{2}\\.log"))
                .forEach(this::processFile);
    }

    private void processFile(Path inputFile) {
        String filename = inputFile.getFileName().toString();
        Matcher matcher = FILENAME_PATTERN.matcher(filename);

        if (!matcher.matches())
            return;

        String type = matcher.group(1);
        String date = matcher.group(2);

        String stateKey = filename + "_last_position";
        int lastPosition = Integer.parseInt(state.getProperty(stateKey, "0"));

        try {
            String content = new String(Files.readAllBytes(inputFile));
            String[] lines = content.split("\n");

            if (lines.length <= 1)
                return; // Только заголовок

            int startLine = Math.max(1, lastPosition + 1);

            if (startLine >= lines.length) {
                logger.debug("No new lines to process in {}", filename);
                return;
            }

            logger.info("Processing {} lines from {}", lines.length - startLine, filename);

            int batchNumber = getNextBatchNumber(type, date);
            int currentBatchCount = 0;
            StringBuilder batchContent = new StringBuilder();

            for (int i = startLine; i < lines.length; i++) {
                if (lines[i].trim().isEmpty())
                    continue;

                batchContent.append(lines[i]).append("\n");
                currentBatchCount++;

                if (currentBatchCount == BATCH_SIZE) {
                    writeBatchFile(type, date, batchNumber, batchContent.toString());
                    batchNumber++;
                    currentBatchCount = 0;
                    batchContent = new StringBuilder();
                    state.setProperty(stateKey, String.valueOf(i));
                    saveState();
                }
            }

            if (currentBatchCount > 0) {
                writeBatchFile(type, date, batchNumber, batchContent.toString());
                state.setProperty(stateKey, String.valueOf(lines.length - 1));
                saveState();
            }

        } catch (IOException e) {
            logger.error("Error processing file: {}", filename, e);
        }
    }

    private int getNextBatchNumber(String type, String date) {
        try {
            return Files.list(Paths.get("."))
                    .filter(path -> Files.isRegularFile(path))
                    .filter(path -> path.toString().matches(type + "-" + date + "-\\d+\\.log"))
                    .mapToInt(path -> {
                        String filename = path.getFileName().toString();
                        try {
                            String numberStr = filename.replaceAll(".*-(\\d+)\\.log", "$1");
                            return Integer.parseInt(numberStr);
                        } catch (NumberFormatException e) {
                            return 0;
                        }
                    })
                    .max()
                    .orElse(0) + 1;
        } catch (IOException e) {
            return 1;
        }
    }

    private void writeBatchFile(String type, String date, int batchNumber, String content) throws IOException {
        String batchFilename = String.format("%s-%s-%04d.log", type, date, batchNumber);
        Files.write(Paths.get(batchFilename), content.getBytes(), StandardOpenOption.CREATE);
        logger.info("Created batch file: {}", batchFilename);
    }
}