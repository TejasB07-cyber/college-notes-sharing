import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class CollegeNotesServer {
    private static NoteRepository repository;

    public static void main(String[] args) throws Exception {
        String jdbcUrl = System.getenv("JDBC_DATABASE_URL");
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            throw new IllegalStateException("Missing JDBC_DATABASE_URL environment variable. Set it to your Neon PostgreSQL JDBC connection string.");
        }
        repository = new NoteRepository(jdbcUrl);
        repository.initialize();

        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        server.createContext("/api/login", exchange -> {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                send(exchange, 405, "{\"error\":\"POST required\"}");
                return;
            }
            Map<String, String> data = readForm(exchange);
            String name = data.getOrDefault("name", "").trim();
            String id = data.getOrDefault("studentId", "").trim();
            if (name.isEmpty() || id.isEmpty()) {
                send(exchange, 400, "{\"error\":\"Name and student ID are required\"}");
                return;
            }
            // POLYMORPHISM: parent reference stores child object.
            User user = new Student(name, id);
            String response = "{\"name\":\"" + json(user.getName()) +
                    "\",\"studentId\":\"" + json(user.getStudentId()) +
                    "\",\"role\":\"" + json(user.getRole()) + "\"}";
            send(exchange, 200, response);
        });

        server.createContext("/api/notes", exchange -> {
            try {
                if (exchange.getRequestMethod().equalsIgnoreCase("GET")) {
                    StringBuilder out = new StringBuilder("[");
                    boolean first = true;
                    for (Note n : repository.getAll()) {
                        if (!first) out.append(",");
                        first = false;
                        out.append("{")
                           .append("\"id\":").append(n.getId()).append(",")
                           .append("\"subject\":\"").append(json(n.getSubject())).append("\",")
                           .append("\"topic\":\"").append(json(n.getTopic())).append("\",")
                           .append("\"content\":\"").append(json(n.getContent())).append("\",")
                           .append("\"uploadedBy\":\"").append(json(n.getUploadedBy())).append("\",")
                           .append("\"uploaderId\":\"").append(json(n.getUploaderId())).append("\"")
                           .append("}");
                    }
                    out.append("]");
                    send(exchange, 200, out.toString());
                    return;
                }
                if (exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                    Map<String, String> data = readForm(exchange);
                    String subject = data.getOrDefault("subject", "").trim();
                    String topic = data.getOrDefault("topic", "").trim();
                    String content = data.getOrDefault("content", "").trim();
                    String name = data.getOrDefault("name", "").trim();
                    String studentId = data.getOrDefault("studentId", "").trim();
                    if (subject.isEmpty() || topic.isEmpty() || content.isEmpty() || name.isEmpty() || studentId.isEmpty()) {
                        send(exchange, 400, "{\"error\":\"Please fill in every field\"}");
                        return;
                    }
                    repository.add(subject, topic, content, name, studentId);
                    send(exchange, 201, "{\"message\":\"Notes uploaded successfully\"}");
                    return;
                }
                send(exchange, 405, "{\"error\":\"Method not allowed\"}");
            } catch (SQLException e) {
                e.printStackTrace();
                send(exchange, 500, "{\"error\":\"Database error. Please try again later.\"}");
            }
        });

        server.createContext("/", exchange -> {
            String requestPath = exchange.getRequestURI().getPath();
            if (requestPath.equals("/")) requestPath = "/index.html";
            Path publicDir = Path.of("public").toAbsolutePath().normalize();
            Path file = publicDir.resolve(requestPath.substring(1)).normalize();
            if (!file.startsWith(publicDir) || !Files.exists(file) || Files.isDirectory(file)) {
                send(exchange, 404, "Not found");
                return;
            }
            byte[] bytes = Files.readAllBytes(file);
            String type = requestPath.endsWith(".css") ? "text/css; charset=utf-8" :
                          requestPath.endsWith(".js") ? "application/javascript; charset=utf-8" :
                          "text/html; charset=utf-8";
            exchange.getResponseHeaders().set("Content-Type", type);
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });

        server.setExecutor(null);
        server.start();
        System.out.println("CampusNotes is running on port " + port);
    }

    private static Map<String, String> readForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> values = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                values.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                           URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }
        return values;
    }

    private static String json(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                    .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    private static void send(HttpExchange exchange, int status, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
