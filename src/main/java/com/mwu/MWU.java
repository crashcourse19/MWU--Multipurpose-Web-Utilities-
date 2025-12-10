package com.mwu;

import com.utils.Settings;
import com.mwu.logger.Logger;
import com.mwu.PortSetter;
import com.mwu.PublicDirSetter;


import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;

public class MWU {

    private int port = 80;
    private String publicDir = "public";
    private HttpServer server;
    private Logger logger = new Logger();

    private Settings settings;

    // Delegate setter classes
    private PortSetter portSetter = new PortSetter(this);
    private PublicDirSetter dirSetter = new PublicDirSetter(this);

    public PortSetter port() { return portSetter; }
    public PublicDirSetter dir() { return dirSetter; }

    // Internal setters used by delegate classes
    void setPortInternal(int port) { 
        this.port = port; 
        logger.info("Port set to " + port); 
    }

    void setPublicDirInternal(String dir) { 
        this.publicDir = dir; 
        logger.info("Public directory set to " + dir); 
    }

    // MIME types
    private static final Map<String,String> mimeTypes = new HashMap<>();
    static {
        mimeTypes.put("html","text/html");
        mimeTypes.put("css","text/css");
        mimeTypes.put("js","application/javascript");
        mimeTypes.put("png","image/png");
        mimeTypes.put("jpg","image/jpeg");
        mimeTypes.put("jpeg","image/jpeg");
        mimeTypes.put("gif","image/gif");
    }

    
    public void start() throws IOException {
        logger.info("Loading settings...");

        try {
            settings = new Settings();
            logger.info("Settings loaded.");
            logger.info("Maintenance mode: " + settings.isMaintenance());
        } catch (Exception e) {
            logger.warn("Could not load settings.json: " + e.getMessage());
        }

        logger.info("Starting the MWU Server...");
        server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/", this::handleRequest);
        logger.info("MWU Server running at http://0.0.0.0:" + port);
        server.start();
    }

    /** Handle HTTP request */
    private void handleRequest(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();

        // Maintenance mode override
        if (settings != null && settings.isMaintenance()) {
            logger.warn("Maintenance mode active — serving maintenance.html");
            path = "maintenance.html";
        } else {
            if (path.equals("/")) path = "index.html";
            if (path.startsWith("/")) path = path.substring(1);
        }

        Path filePath = Path.of(publicDir, path);

        if (!Files.exists(filePath)) {
            exchange.sendResponseHeaders(404, -1);
            logger.warn("File not found: " + filePath);
            return;
        }

        byte[] bytes = Files.readAllBytes(filePath);
        String ext = getExtension(filePath.toString());
        String mime = mimeTypes.getOrDefault(ext, "application/octet-stream");

        exchange.getResponseHeaders().add("Content-Type", mime);
        exchange.sendResponseHeaders(200, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }

        logger.info("Served file: " + filePath);
    }

    private String getExtension(String filename) {
        int i = filename.lastIndexOf('.');
        return (i == -1) ? "" : filename.substring(i+1);
    }
}
