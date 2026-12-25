package banking;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Serves the three GUI pages and connects them to the supplied banking code:
 * GUI -> BankServer -> ClientController -> AccountService -> Account.
 * It contains no banking rules of its own. Data is in memory, so a restart resets it.
 */
public class BankServer {
    static AccountService service;
    static ClientController controller;
    static final Map<String, String> owners = new LinkedHashMap<>();    // account number -> client name
    static final Map<String, String> passwords = new HashMap<>();       // username -> password
    static final List<String> log = new ArrayList<>();                  // activity log / statement lines

    public static void main(String[] args) throws IOException {
        // "java banking.BankServer" uses port 8080. The UI tests pass their own port,
        // which also turns on /test/reset and /test/stop.
        boolean testMode = args.length > 0;
        int port = testMode ? Integer.parseInt(args[0]) : 8080;

        loadStartingData();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", BankServer::servePage);
        server.createContext("/api/", BankServer::serveApi);
        if (testMode) {
            server.createContext("/test/reset", exchange -> {
                loadStartingData();
                send(exchange, 200, "text/plain", "reset".getBytes(StandardCharsets.UTF_8));
            });
            server.createContext("/test/stop", exchange -> {
                send(exchange, 200, "text/plain", "stopped".getBytes(StandardCharsets.UTF_8));
                System.exit(0);
            });
        }
        server.start();
        System.out.println("Open http://localhost:" + port + "/login.html");
    }

    static void loadStartingData() {
        service = new AccountService();
        controller = new ClientController(service);
        owners.clear();
        passwords.clear();
        log.clear();
        passwords.put("admin", "admin123");
        addClient("ACC-1001", "John Doe", 1000, "Verified");
        addClient("ACC-1002", "Sara Ali", 500, "Suspended");
        addClient("ACC-1003", "Omar Hassan", 300, "Closed");
        addClient("ACC-1004", "Mona Adel", 100, "Unverified");
        addClient("ACC-1005", "Ali Samir", 5000, "Verified");
        addClient("ACC-1006", "Laila Nour", 200, "Verified");
    }

    static void addClient(String number, String name, double balance, String status) {
        service.addAccount(new Account(number, balance, status));
        owners.put(number, name);
        passwords.put(number, "1234");
    }

    static void servePage(HttpExchange exchange) throws IOException {
        String page = exchange.getRequestURI().getPath().substring(1);
        if (!List.of("login.html", "dashboard.html", "admin.html", "style.css").contains(page)) {
            send(exchange, 404, "text/plain", "Not found".getBytes(StandardCharsets.UTF_8));
            return;
        }
        String type = page.endsWith(".css") ? "text/css" : "text/html; charset=utf-8";
        send(exchange, 200, type, Files.readAllBytes(Path.of("web", page)));
    }

    static void serveApi(HttpExchange exchange) throws IOException {
        Map<String, String> form = readForm(exchange);
        String account = form.getOrDefault("account", "");
        String json;
        switch (exchange.getRequestURI().getPath()) {
            case "/api/login":    json = login(form); break;
            case "/api/accounts": json = accounts(); break;
            case "/api/deposit":
            case "/api/withdraw":
            case "/api/transfer": json = message(transaction(exchange.getRequestURI().getPath(), account, form)); break;
            case "/api/status":   json = message(changeStatus(account, form.getOrDefault("trigger", ""))); break;
            default:              json = message("Unknown request");
        }
        send(exchange, 200, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    static String login(Map<String, String> form) {
        String user = form.getOrDefault("username", "");
        boolean isAdmin = "Administrator".equals(form.get("role"));
        boolean ok = passwords.containsKey(user)
                && passwords.get(user).equals(form.get("password"))
                && user.equals("admin") == isAdmin;
        return "{\"ok\":" + ok + "}";
    }

    static String transaction(String path, String account, Map<String, String> form) {
        double amount;
        try {
            amount = Double.parseDouble(form.getOrDefault("amount", ""));
        } catch (NumberFormatException e) {
            return "Invalid amount";
        }
        String result;
        String target = form.getOrDefault("target", "");
        if (path.endsWith("deposit")) {
            result = controller.handleDeposit(account, amount);
        } else if (path.endsWith("withdraw")) {
            result = controller.handleWithdrawal(account, amount);
        } else {
            result = controller.handleTransfer(account, target, amount);
        }
        if (result.endsWith("successful")) {
            String to = path.endsWith("transfer") ? " to " + target : "";
            log.add(account + ": " + result + String.format(Locale.US, " $%.2f", amount) + to);
        }
        return result;
    }

    static String changeStatus(String number, String trigger) {
        Account account = service.findAccount(number);
        if (account == null) return "Account not found";
        String before = account.getStatus();
        account.updateStatus(trigger);
        String after = account.getStatus();
        String result = before.equals(after)
                ? "Action blocked: not allowed for a " + before + " account"
                : "Status changed from " + before + " to " + after;
        log.add(number + ": " + result);
        return result;
    }

    static String accounts() {
        List<String> rows = new ArrayList<>();
        for (String number : owners.keySet()) {
            Account a = service.findAccount(number);
            rows.add(String.format(Locale.US,
                    "{\"number\":\"%s\",\"name\":\"%s\",\"balance\":%.2f,\"status\":\"%s\"}",
                    number, owners.get(number), a.getBalance(), a.getStatus()));
        }
        List<String> lines = new ArrayList<>();
        for (String line : log) lines.add("\"" + line + "\"");
        return "{\"accounts\":[" + String.join(",", rows) + "],\"log\":[" + String.join(",", lines) + "]}";
    }

    static String message(String text) {
        return "{\"message\":\"" + text + "\"}";
    }

    static Map<String, String> readForm(HttpExchange exchange) throws IOException {
        Map<String, String> form = new HashMap<>();
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                form.put(parts[0], URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }
        return form;
    }

    static void send(HttpExchange exchange, int code, String type, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(code, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }
}
