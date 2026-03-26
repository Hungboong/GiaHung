import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Executors;

public class Main {
    private static final int DEFAULT_PORT = 8080;
    private static final Path INDEX_FILE = Path.of("src", "index.html");
    private static final byte[] METHOD_NOT_ALLOWED = "Method Not Allowed".getBytes(StandardCharsets.UTF_8);
    private static final byte[] NOT_FOUND = "Not Found".getBytes(StandardCharsets.UTF_8);

    public static void main(String[] args) throws IOException {
        int port = resolvePort();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", Main::handleIndex);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();

        System.out.println("HTTP server running at http://0.0.0.0:" + port);
    }

    private static void handleIndex(HttpExchange exchange) throws IOException {
        try {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "GET");
                sendResponse(exchange, 405, "text/plain; charset=UTF-8", METHOD_NOT_ALLOWED);
                return;
            }

            if (!"/".equals(exchange.getRequestURI().getPath())) {
                sendResponse(exchange, 404, "text/plain; charset=UTF-8", NOT_FOUND);
                return;
            }

            byte[] response = loadIndexHtml();
            sendResponse(exchange, 200, "text/html; charset=UTF-8", response);
        } finally {
            exchange.close();
        }
    }

    private static byte[] loadIndexHtml() throws IOException {
        if (Files.exists(INDEX_FILE)) {
            return Files.readAllBytes(INDEX_FILE);
        }

        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <title>Java HTTP Server</title>
                </head>
                <body>
                    <h1>Java HTTP Server is running</h1>
                </body>
                </html>
                """.getBytes(StandardCharsets.UTF_8);
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String contentType, byte[] response)
            throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(statusCode, response.length);
        try (OutputStream responseBody = exchange.getResponseBody()) {
            responseBody.write(response);
        }
    }

    private static int resolvePort() {
        String rawPort = System.getenv("PORT");
        if (rawPort == null || rawPort.isBlank()) {
            return DEFAULT_PORT;
        }

        try {
            return Integer.parseInt(rawPort);
        } catch (NumberFormatException ignored) {
            System.err.println("Invalid PORT value '" + rawPort + "', falling back to " + DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }
}
