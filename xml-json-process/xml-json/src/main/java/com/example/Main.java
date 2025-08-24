package com.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage:");
            System.out.println("  java -cp target/xml-json-processor-1.0-SNAPSHOT.jar com.example.Main server");
            System.out.println("  java -cp target/xml-json-processor-1.0-SNAPSHOT.jar com.example.Main processor");
            return;
        }

        switch (args[0]) {
            case "server":
                logger.info("Starting XML to JSON Server...");
                startServer();
                break;
            case "processor":
                logger.info("Starting File Processor...");
                startProcessor();
                break;
            default:
                logger.error("Unknown command: {}", args[0]);
                break;
        }
    }

    private static void startServer() {
        try {
            XmlToJsonServer server = new XmlToJsonServer();
            server.start();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                logger.info("Shutting down server...");
                server.stop();
            }));

            while (true) {
                Thread.sleep(1000);
            }

        } catch (Exception e) {
            logger.error("Failed to start server", e);
        }
    }

    private static void startProcessor() {
        try {
            FileProcessor processor = new FileProcessor();
            processor.start();
        } catch (Exception e) {
            logger.error("Failed to start processor", e);
        }
    }
}