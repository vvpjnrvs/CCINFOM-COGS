import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class ApiServer {
    private static final ViewDAO dao = new ViewDAO();
    
    interface Endpoint { Object handle(Map<String, String> params) throws Exception; }

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(3000), 0);

        server.createContext("/", ApiServer::serveHtml);
        server.createContext("/api/login", ex -> api(ex, p -> dao.login(p.get("username"))));
        server.createContext("/api/library", ex -> api(ex, p -> dao.library(Integer.parseInt(p.get("steam_id")))));
        server.createContext("/api/transactions", ex -> api(ex, p -> dao.transactions(Integer.parseInt(p.get("steam_id")))));
        server.createContext("/api/topgames", ex -> api(ex, p -> dao.topGames()));

        server.start();
        System.out.println("COGS running at http://localhost:3000");
    }

    // helpers
    private static void serveHtml(HttpExchange ex) throws IOException {
        if (!ex.getRequestURI().getPath().equals("/")) { send(ex, 404, "text/plain", "Not found"); return; }
        Path file = Path.of("ui", "index.html");   // relative to the project folder
        if (!Files.exists(file)) { send(ex, 404, "text/plain", "ui/index.html not found"); return; }
        send(ex, 200, "text/html; charset=utf-8", Files.readString(file));
    }

    private static void api(HttpExchange ex, Endpoint endpoint) throws IOException {
        try {
            Object result = endpoint.handle(parseQuery(ex.getRequestURI().getRawQuery()));
            if (result == null) send(ex, 404, "application/json", "{\"error\":\"Not found\"}");
            else send(ex, 200, "application/json", toJson(result));
        } catch (Exception e) {
            e.printStackTrace();
            send(ex, 500, "application/json", toJson(Map.of("error", String.valueOf(e.getMessage()))));
        }
    }

    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null) return map;
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
        }
        return map;
    }

    private static void send(HttpExchange ex, int status, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", type);
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    // jsonion
    private static String toJson(Object o) {
        if (o == null) return "null";
        if (o instanceof Number || o instanceof Boolean) return o.toString();
        if (o instanceof Map<?, ?> m) {
            StringJoiner sj = new StringJoiner(",", "{", "}");
            m.forEach((k, v) -> sj.add(toJson(String.valueOf(k)) + ":" + toJson(v)));
            return sj.toString();
        }
        if (o instanceof Collection<?> c) {
            StringJoiner sj = new StringJoiner(",", "[", "]");
            c.forEach(v -> sj.add(toJson(v)));
            return sj.toString();
        }
        String s = o.toString()
                .replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
        return "\"" + s + "\"";
    }
}