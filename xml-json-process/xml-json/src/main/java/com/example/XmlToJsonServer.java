package com.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

public class XmlToJsonServer {
    private static final Logger logger = LoggerFactory.getLogger(XmlToJsonServer.class);
    private static final int PORT = 9091;
    private static final Map<String, Integer> recordCounts = new ConcurrentHashMap<>();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final XmlMapper xmlMapper = new XmlMapper();

    private HttpServer server;

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", PORT), 0);
        server.createContext("/", new XmlHandler());
        server.setExecutor(null);
        server.start();
        logger.info("XML to JSON Server started on port {}", PORT);
        logger.info("Endpoint: http://127.0.0.1:{}/", PORT);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            logger.info("Server stopped");
        }
    }

    static class XmlHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                handlePostRequest(exchange);
            } else {
                exchange.sendResponseHeaders(405, -1); // Method Not Allowed
            }
        }

        private void handlePostRequest(HttpExchange exchange) throws IOException {
            try {
                String xmlContent = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                logger.debug("Received XML: {}", xmlContent);

                String jsonResult = convertXmlToJson(xmlContent);
                String type = extractTypeFromXml(xmlContent);

                saveToFile(type, jsonResult);

                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, jsonResult.length());

                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(jsonResult.getBytes());
                }

                logger.info("Processed XML message of type: {}", type);

            } catch (Exception e) {
                logger.error("Error processing request", e);
                String errorResponse = "Error processing XML: " + e.getMessage();
                exchange.sendResponseHeaders(400, errorResponse.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(errorResponse.getBytes());
                }
            }
        }

        private String convertXmlToJson(String xmlContent) throws Exception {
            Object xmlObject = xmlMapper.readValue(xmlContent, Object.class);
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(xmlObject);
        }

        private String extractTypeFromXml(String xmlContent) throws Exception {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(xmlContent.getBytes()));

            NodeList typeNodes = doc.getElementsByTagName("Type");
            if (typeNodes.getLength() > 0) {
                return typeNodes.item(0).getTextContent();
            }
            return "Unknown";
        }

        private synchronized void saveToFile(String type, String jsonContent) throws IOException {
            String date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            String filename = type + "-" + date + ".log";
            Path filePath = Paths.get(filename);

            int currentCount;
            if (Files.exists(filePath)) {
                String firstLine = Files.lines(filePath).findFirst().orElse("");
                if (firstLine.startsWith("RecordCount:")) {
                    currentCount = Integer.parseInt(firstLine.split(":")[1]);
                } else {
                    currentCount = 0;
                }
            } else {
                currentCount = 0;
            }

            String newHeader = "RecordCount:" + (currentCount + 1) + "\n";
            String contentToWrite = jsonContent + "\n";

            if (Files.exists(filePath)) {
                byte[] existingContent = Files.readAllBytes(filePath);
                String contentStr = new String(existingContent);

                if (contentStr.startsWith("RecordCount:")) {
                    int firstNewline = contentStr.indexOf('\n');
                    if (firstNewline != -1) {
                        contentToWrite = newHeader + contentStr.substring(firstNewline + 1) + contentToWrite;
                    }
                } else {
                    contentToWrite = newHeader + contentStr + contentToWrite;
                }
            } else {
                contentToWrite = newHeader + contentToWrite;
            }

            Files.write(filePath, contentToWrite.getBytes(), StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
            recordCounts.put(filename, currentCount + 1);

            logger.debug("Saved to file: {} ({} records)", filename, currentCount + 1);
        }
    }
}