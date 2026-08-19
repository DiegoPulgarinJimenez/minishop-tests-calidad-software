package com.minishop.web;

import com.minishop.auth.PasswordValidator;
import com.minishop.cart.InsufficientStockException;
import com.minishop.cart.Product;
import com.minishop.cart.ShoppingCart;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Servidor web muy simple, pensado solo para DEMOSTRAR en vivo los módulos
 * de auth y cart. No usa ningún framework: solo com.sun.net.httpserver,
 * que viene incluido en el JDK, así que no agrega dependencias al proyecto.
 *
 * Ejecutar con: ./gradlew runWeb   (o .\gradlew.bat runWeb en Windows)
 * Luego abrir: http://localhost:8080
 */
public class WebApp {

    private static final int PORT = 8080;
    private static final PasswordValidator PASSWORD_VALIDATOR = new PasswordValidator();

    // Estado en memoria, compartido entre requests. Suficiente para una demo
    // de un solo usuario en vivo (no está pensado para producción).
    private static Map<String, Product> products;
    private static ShoppingCart cart;

    public static void main(String[] args) throws IOException {
        resetState();

        int port = Integer.parseInt(System.getProperty("minishop.port", String.valueOf(PORT)));
        HttpServer server;
        try {
            server = HttpServer.create(new InetSocketAddress(port), 0);
        } catch (java.net.BindException e) {
            System.err.println();
            System.err.println("No se pudo iniciar el servidor: el puerto " + port + " ya está en uso.");
            System.err.println("Esto suele pasar si dejaste corriendo una ejecución anterior de 'runWeb'.");
            System.err.println();
            System.err.println("Para solucionarlo en Windows (PowerShell):");
            System.err.println("  netstat -ano | findstr :" + port);
            System.err.println("  taskkill /PID <el_pid_que_aparezca> /F");
            System.err.println();
            System.err.println("En Linux/Mac:");
            System.err.println("  lsof -i :" + port);
            System.err.println("  kill -9 <el_pid_que_aparezca>");
            System.err.println();
            System.err.println("O usa otro puerto: .\\gradlew.bat runWeb -Dminishop.port=8081");
            System.exit(1);
            return;
        }

        server.createContext("/", WebApp::handleStatic);
        server.createContext("/api/products", WebApp::handleProducts);
        server.createContext("/api/validate-password", WebApp::handleValidatePassword);
        server.createContext("/api/cart/add", exchange -> handleCartMutation(exchange, WebApp::addToCart));
        server.createContext("/api/cart/remove", exchange -> handleCartMutation(exchange, WebApp::removeFromCart));
        server.createContext("/api/cart/discount", exchange -> handleCartMutation(exchange, WebApp::applyDiscount));
        server.createContext("/api/cart/checkout", WebApp::handleCheckout);
        server.createContext("/api/cart", WebApp::handleGetCart);
        server.createContext("/api/reset", WebApp::handleReset);

        server.setExecutor(null); // servidor de un solo hilo: perfecto para una demo
        server.start();

        System.out.println("MiniShop web demo corriendo en http://localhost:" + port);
        System.out.println("Presiona Ctrl+C para detenerlo.");
    }

    private static void resetState() {
        Map<String, Product> demoProducts = new LinkedHashMap<>();
        demoProducts.put("P1", new Product("P1", "Laptop", new BigDecimal("1000.00"), 5));
        demoProducts.put("P2", new Product("P2", "Mouse", new BigDecimal("20.00"), 10));
        demoProducts.put("P3", new Product("P3", "Teclado mecánico", new BigDecimal("45.50"), 8));
        demoProducts.put("P4", new Product("P4", "Monitor 4K", new BigDecimal("320.00"), 3));
        demoProducts.put("P5", new Product("P5", "Audífonos", new BigDecimal("60.00"), 12));
        products = demoProducts;
        cart = new ShoppingCart();
    }

    // ---------- Handlers ----------

    private static void handleStatic(HttpExchange exchange) throws IOException {
        try (InputStream in = WebApp.class.getResourceAsStream("/static/index.html")) {
            if (in == null) {
                sendText(exchange, 404, "text/plain", "index.html no encontrado en resources");
                return;
            }
            byte[] bytes = in.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    private static void handleProducts(HttpExchange exchange) throws IOException {
        StringBuilder json = new StringBuilder("[");
        boolean first = true;
        for (Product p : products.values()) {
            if (!first) json.append(",");
            first = false;
            json.append(productJson(p));
        }
        json.append("]");
        sendJson(exchange, 200, json.toString());
    }

    private static void handleValidatePassword(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Método no permitido\"}");
            return;
        }
        Map<String, String> form = readForm(exchange);
        String password = form.get("password");
        boolean valid = PASSWORD_VALIDATOR.isValid(password);
        sendJson(exchange, 200, String.format(Locale.US, "{\"valid\":%b}", valid));
    }

    private static void handleGetCart(HttpExchange exchange) throws IOException {
        sendJson(exchange, 200, cartJson());
    }

    private static void handleCartMutation(HttpExchange exchange, CartAction action) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Método no permitido\"}");
            return;
        }
        Map<String, String> form = readForm(exchange);
        try {
            action.run(form);
            sendJson(exchange, 200, cartJson());
        } catch (InsufficientStockException | IllegalArgumentException e) {
            sendJson(exchange, 400, "{\"error\":" + jsonString(e.getMessage()) + "}");
        }
    }

    private static void handleCheckout(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Método no permitido\"}");
            return;
        }
        try {
            BigDecimal total = cart.getTotal();
            cart.checkout();
            sendJson(exchange, 200, String.format(Locale.US,
                    "{\"message\":\"Compra realizada con éxito\",\"total\":%s}", total.toPlainString()));
        } catch (IllegalStateException e) {
            sendJson(exchange, 400, "{\"error\":" + jsonString(e.getMessage()) + "}");
        }
    }

    private static void handleReset(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Método no permitido\"}");
            return;
        }
        resetState();
        sendJson(exchange, 200, cartJson());
    }

    // ---------- Acciones sobre el carrito (comparten la validación de errores) ----------

    private interface CartAction {
        void run(Map<String, String> form);
    }

    private static void addToCart(Map<String, String> form) {
        Product product = requireProduct(form.get("productId"));
        int quantity = parseQuantity(form.get("quantity"));
        cart.addProduct(product, quantity);
    }

    private static void removeFromCart(Map<String, String> form) {
        String productId = form.get("productId");
        int quantity = parseQuantity(form.get("quantity"));
        cart.removeProduct(productId, quantity);
    }

    private static void applyDiscount(Map<String, String> form) {
        cart.applyDiscountCode(form.get("code"));
    }

    private static Product requireProduct(String productId) {
        Product product = products.get(productId);
        if (product == null) {
            throw new IllegalArgumentException("Producto no encontrado: " + productId);
        }
        return product;
    }

    private static int parseQuantity(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cantidad inválida: " + raw);
        }
    }

    // ---------- JSON (a mano, sin dependencias externas) ----------

    private static String productJson(Product p) {
        return String.format(Locale.US,
                "{\"id\":%s,\"name\":%s,\"price\":%s,\"stock\":%d}",
                jsonString(p.getId()), jsonString(p.getName()),
                p.getPrice().toPlainString(), p.getStock());
    }

    private static String cartJson() {
        StringBuilder items = new StringBuilder("[");
        boolean first = true;
        for (var item : cart.getItems()) {
            if (!first) items.append(",");
            first = false;
            items.append(String.format(Locale.US,
                    "{\"productId\":%s,\"name\":%s,\"quantity\":%d,\"unitPrice\":%s,\"subtotal\":%s}",
                    jsonString(item.getProduct().getId()), jsonString(item.getProduct().getName()),
                    item.getQuantity(), item.getProduct().getPrice().toPlainString(),
                    item.getSubtotal().toPlainString()));
        }
        items.append("]");

        String discountCode = cart.getAppliedDiscountCode();
        return String.format(Locale.US,
                "{\"items\":%s,\"subtotal\":%s,\"discountCode\":%s,\"discountAmount\":%s,\"total\":%s,\"isEmpty\":%b}",
                items, cart.getSubtotal().toPlainString(),
                discountCode == null ? "null" : jsonString(discountCode),
                cart.getDiscountAmount().toPlainString(), cart.getTotal().toPlainString(), cart.isEmpty());
    }

    private static String jsonString(String s) {
        if (s == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                default -> sb.append(c);
            }
        }
        return sb.append("\"").toString();
    }

    // ---------- Utilidades HTTP ----------

    private static Map<String, String> readForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> result = new LinkedHashMap<>();
        if (body.isBlank()) {
            return result;
        }
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String value = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            result.put(key, value);
        }
        return result;
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        sendText(exchange, status, "application/json; charset=utf-8", json);
    }

    private static void sendText(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
