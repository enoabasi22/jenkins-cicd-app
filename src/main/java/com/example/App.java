package com.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class App {

    static final String VERSION = "1.0.0";

    private final CurrencyConverter converter = new CurrencyConverter();

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8081"));
        new App().start(port);
    }

    public HttpServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/health",
                ex -> send(ex, 200, "{\"status\":\"ok\",\"version\":\"" + VERSION + "\"}"));
        server.createContext("/rates", ex -> send(ex, 200, ratesJson()));
        server.createContext("/convert", this::handleConvert);
        server.start();
        System.out.println("Naira converter running on port " + port);
        return server;
    }

    private void handleConvert(HttpExchange ex) throws IOException {
        Map<String, String> query = parseQuery(ex.getRequestURI().getQuery());
        try {
            double amount = Double.parseDouble(query.getOrDefault("amount", ""));
            String from = query.getOrDefault("from", "");
            String to = query.getOrDefault("to", "");
            double result = converter.convert(amount, from, to);
            send(ex, 200, "{\"amount\":" + amount
                    + ",\"from\":\"" + from.toUpperCase()
                    + "\",\"to\":\"" + to.toUpperCase()
                    + "\",\"result\":" + result + "}");
        } catch (NumberFormatException e) {
            send(ex, 400, "{\"error\":\"Amount must be a number\"}");
        } catch (IllegalArgumentException e) {
            send(ex, 400, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    private String ratesJson() {
        StringBuilder json = new StringBuilder("{\"base\":\"NGN\",\"rates\":{");
        boolean first = true;
        for (Map.Entry<String, Double> entry : new TreeMap<>(converter.getRates()).entrySet()) {
            if (!first) {
                json.append(",");
            }
            json.append("\"").append(entry.getKey()).append("\":").append(entry.getValue());
            first = false;
        }
        return json.append("}}").toString();
    }

    private Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.isEmpty()) {
            return params;
        }
        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                params.put(parts[0], parts[1]);
            }
        }
        return params;
    }

    private void send(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}

    private void send (HttpExchange ex, int status, String body) throws IOException {
        byte []
    }