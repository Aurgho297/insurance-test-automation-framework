package com.aurgho.coi;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * COI (Certificate of Insurance) Compliance API - the system under test for the API suite.
 *
 * Built on the JDK's own HTTP server, so it needs no extra libraries. In-memory storage.
 *
 * Endpoints (all under /api, all except /health need header X-API-Key):
 *   GET    /health
 *   GET    /requirements                     list requirement profiles
 *   GET    /requirements/{name}              one profile (STANDARD, HIGH_RISK)
 *   POST   /vendors                          create vendor {name, requirementProfile}
 *   GET    /vendors                          list vendors
 *   GET    /vendors/{id}                     one vendor
 *   DELETE /vendors/{id}                     delete vendor and its certificates
 *   POST   /vendors/{id}/certificates        upload a certificate (validated)
 *   GET    /vendors/{id}/certificates        list certificates
 *   GET    /vendors/{id}/compliance          evaluate the latest certificate against the profile
 *
 * Run on its own:  mvn compile exec:java   (port 8080, key from env COI_API_KEY or "demo-qa-key-123")
 */
public final class CoiApiServer {

    public static final String API_KEY_HEADER = "X-API-Key";
    public static final String DEFAULT_API_KEY = "demo-qa-key-123";

    private final HttpServer server;
    private final String apiKey;

    private final Map<String, Vendor> vendors = new ConcurrentHashMap<>();
    private final Map<String, List<Certificate>> certificates = new ConcurrentHashMap<>();
    private final AtomicInteger vendorSeq = new AtomicInteger(1000);
    private final AtomicInteger certSeq = new AtomicInteger(5000);

    private CoiApiServer(int port, String apiKey) throws IOException {
        this.apiKey = apiKey;
        this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        this.server.createContext("/api", this::handle);
        this.server.setExecutor(Executors.newFixedThreadPool(8));
    }

    /** Starts the API. Port 0 picks any free port (used by the test suite). */
    public static CoiApiServer start(int port, String apiKey) {
        try {
            CoiApiServer s = new CoiApiServer(port, apiKey);
            s.server.start();
            return s;
        } catch (IOException e) {
            throw new IllegalStateException("Could not start COI API on port " + port, e);
        }
    }

    public int port() {
        return server.getAddress().getPort();
    }

    public String baseUrl() {
        return "http://localhost:" + port() + "/api";
    }

    public void stop() {
        server.stop(0);
    }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        String key = System.getenv().getOrDefault("COI_API_KEY", DEFAULT_API_KEY);
        CoiApiServer s = start(port, key);
        System.out.println("COI Compliance API running at " + s.baseUrl() + "  (header " + API_KEY_HEADER + ": " + key + ")");
    }

    // ------------------------------------------------------------------ routing

    private void handle(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod().toUpperCase();
            String path = ex.getRequestURI().getPath().replaceAll("/+$", "");
            String[] parts = path.substring("/api".length()).replaceFirst("^/", "").split("/");
            // parts[0] = resource, parts[1] = id, parts[2] = sub-resource

            if (parts.length == 1 && parts[0].equals("health")) {
                route(ex, method, Set.of("GET"), () -> send(ex, 200, Map.of("status", "UP")));
                return;
            }
            if (!apiKey.equals(ex.getRequestHeaders().getFirst(API_KEY_HEADER))) {
                send(ex, 401, error("UNAUTHORIZED", "Missing or invalid " + API_KEY_HEADER + " header"));
                return;
            }

            if (parts[0].equals("requirements")) {
                if (parts.length == 1) {
                    route(ex, method, Set.of("GET"), () -> send(ex, 200,
                            RequirementProfile.ALL.stream().map(RequirementProfile::toJson).collect(Collectors.toList())));
                } else if (parts.length == 2) {
                    route(ex, method, Set.of("GET"), () -> {
                        RequirementProfile p = RequirementProfile.byName(parts[1]);
                        if (p == null) {
                            send(ex, 404, error("PROFILE_NOT_FOUND", "No requirement profile named " + parts[1]));
                        } else {
                            send(ex, 200, p.toJson());
                        }
                    });
                } else {
                    notFound(ex);
                }
                return;
            }

            if (parts[0].equals("vendors")) {
                if (parts.length == 1) {
                    route(ex, method, Set.of("GET", "POST"), () -> {
                        if (method.equals("POST")) {
                            createVendor(ex);
                        } else {
                            send(ex, 200, vendors.values().stream().map(Vendor::toJson).collect(Collectors.toList()));
                        }
                    });
                    return;
                }
                Vendor vendor = vendors.get(parts[1]);
                if (parts.length == 2) {
                    route(ex, method, Set.of("GET", "DELETE"), () -> {
                        if (vendor == null) {
                            vendorNotFound(ex, parts[1]);
                        } else if (method.equals("DELETE")) {
                            vendors.remove(vendor.id());
                            certificates.remove(vendor.id());
                            send(ex, 204, null);
                        } else {
                            send(ex, 200, vendor.toJson());
                        }
                    });
                    return;
                }
                if (parts.length == 3 && parts[2].equals("certificates")) {
                    route(ex, method, Set.of("GET", "POST"), () -> {
                        if (vendor == null) {
                            vendorNotFound(ex, parts[1]);
                        } else if (method.equals("POST")) {
                            uploadCertificate(ex, vendor);
                        } else {
                            send(ex, 200, certificatesOf(vendor).stream().map(Certificate::toJson).collect(Collectors.toList()));
                        }
                    });
                    return;
                }
                if (parts.length == 3 && parts[2].equals("compliance")) {
                    route(ex, method, Set.of("GET"), () -> {
                        if (vendor == null) {
                            vendorNotFound(ex, parts[1]);
                        } else {
                            List<Certificate> certs = certificatesOf(vendor);
                            Certificate latest = certs.isEmpty() ? null : certs.get(certs.size() - 1);
                            send(ex, 200, ComplianceEngine.evaluate(vendor, latest, LocalDate.now()));
                        }
                    });
                    return;
                }
            }
            notFound(ex);
        } catch (RuntimeException e) {
            send(ex, 500, error("INTERNAL_ERROR", e.getClass().getSimpleName() + ": " + e.getMessage()));
        } finally {
            ex.close();
        }
    }

    @FunctionalInterface
    private interface Action {
        void run() throws IOException;
    }

    private void route(HttpExchange ex, String method, Set<String> allowed, Action action) throws IOException {
        if (!allowed.contains(method)) {
            ex.getResponseHeaders().add("Allow", String.join(", ", allowed));
            send(ex, 405, error("METHOD_NOT_ALLOWED", method + " is not supported on this endpoint"));
            return;
        }
        action.run();
    }

    // ------------------------------------------------------------------ handlers

    private void createVendor(HttpExchange ex) throws IOException {
        Map<String, Object> body = readObject(ex);
        if (body == null) {
            return;
        }
        List<Map<String, Object>> errors = new ArrayList<>();
        Object name = body.get("name");
        if (!(name instanceof String s) || s.isBlank()) {
            errors.add(fieldError("name", "is required"));
        }
        RequirementProfile profile = RequirementProfile.byName(body.getOrDefault("requirementProfile", "STANDARD"));
        if (profile == null) {
            errors.add(fieldError("requirementProfile", "must be one of STANDARD, HIGH_RISK"));
        }
        if (!errors.isEmpty()) {
            send(ex, 400, validationError(errors));
            return;
        }
        Vendor v = new Vendor("V-" + vendorSeq.incrementAndGet(), name.toString().trim(), profile, LocalDate.now());
        vendors.put(v.id(), v);
        certificates.put(v.id(), new CopyOnWriteArrayList<>());
        ex.getResponseHeaders().add("Location", "/api/vendors/" + v.id());
        send(ex, 201, v.toJson());
    }

    private void uploadCertificate(HttpExchange ex, Vendor vendor) throws IOException {
        Map<String, Object> body = readObject(ex);
        if (body == null) {
            return;
        }
        List<Map<String, Object>> errors = new ArrayList<>();

        Object insurer = body.get("insurer");
        if (!(insurer instanceof String s) || s.isBlank()) {
            errors.add(fieldError("insurer", "is required"));
        }
        Object policy = body.get("policyNumber");
        if (!(policy instanceof String p) || !p.matches("[A-Za-z0-9-]{5,20}")) {
            errors.add(fieldError("policyNumber", "is required: 5-20 letters, digits or dashes"));
        }
        Object additional = body.get("additionalInsured");
        if (!(additional instanceof Boolean)) {
            errors.add(fieldError("additionalInsured", "is required and must be true or false"));
        }

        List<Coverage> coverages = new ArrayList<>();
        Object rawCoverages = body.get("coverages");
        if (!(rawCoverages instanceof List<?> list) || list.isEmpty()) {
            errors.add(fieldError("coverages", "must contain at least one coverage"));
        } else {
            Set<CoverageType> seen = EnumSet.noneOf(CoverageType.class);
            for (int i = 0; i < list.size(); i++) {
                String f = "coverages[" + i + "]";
                if (!(list.get(i) instanceof Map<?, ?> c)) {
                    errors.add(fieldError(f, "must be an object"));
                    continue;
                }
                CoverageType type = CoverageType.fromText(c.get("type"));
                Long occ = positiveLong(c.get("perOccurrenceLimit"));
                Long agg = positiveLong(c.get("aggregateLimit"));
                LocalDate eff = date(c.get("effectiveDate"));
                LocalDate exp = date(c.get("expiryDate"));

                if (type == null) {
                    errors.add(fieldError(f + ".type", "must be one of GENERAL_LIABILITY, AUTO_LIABILITY, WORKERS_COMPENSATION, UMBRELLA"));
                } else if (!seen.add(type)) {
                    errors.add(fieldError(f + ".type", type + " appears more than once"));
                }
                if (occ == null) {
                    errors.add(fieldError(f + ".perOccurrenceLimit", "must be a positive whole number"));
                }
                if (agg == null) {
                    errors.add(fieldError(f + ".aggregateLimit", "must be a positive whole number"));
                }
                if (occ != null && agg != null && agg < occ) {
                    errors.add(fieldError(f + ".aggregateLimit", "cannot be lower than perOccurrenceLimit"));
                }
                if (eff == null) {
                    errors.add(fieldError(f + ".effectiveDate", "must be a date in YYYY-MM-DD format"));
                }
                if (exp == null) {
                    errors.add(fieldError(f + ".expiryDate", "must be a date in YYYY-MM-DD format"));
                }
                if (eff != null && exp != null && !exp.isAfter(eff)) {
                    errors.add(fieldError(f + ".expiryDate", "must be after effectiveDate"));
                }
                if (type != null && occ != null && agg != null && eff != null && exp != null) {
                    coverages.add(new Coverage(type, occ, agg, eff, exp));
                }
            }
        }

        if (!errors.isEmpty()) {
            send(ex, 400, validationError(errors));
            return;
        }
        Certificate cert = new Certificate("C-" + certSeq.incrementAndGet(), vendor.id(), insurer.toString().trim(),
                policy.toString(), (Boolean) additional, coverages, LocalDate.now());
        certificatesOf(vendor).add(cert);
        send(ex, 201, cert.toJson());
    }

    private List<Certificate> certificatesOf(Vendor v) {
        return certificates.computeIfAbsent(v.id(), k -> new CopyOnWriteArrayList<>());
    }

    // ------------------------------------------------------------------ helpers

    @SuppressWarnings("unchecked")
    private Map<String, Object> readObject(HttpExchange ex) throws IOException {
        String text;
        try (InputStream in = ex.getRequestBody()) {
            text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try {
            Object parsed = Json.parse(text);
            if (parsed instanceof Map) {
                return (Map<String, Object>) parsed;
            }
            send(ex, 400, error("INVALID_JSON", "Request body must be a JSON object"));
        } catch (IllegalArgumentException e) {
            send(ex, 400, error("INVALID_JSON", e.getMessage()));
        }
        return null;
    }

    private static Long positiveLong(Object v) {
        if (v instanceof Long l && l > 0) {
            return l;
        }
        return null;
    }

    private static LocalDate date(Object v) {
        if (!(v instanceof String s)) {
            return null;
        }
        try {
            return LocalDate.parse(s);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void notFound(HttpExchange ex) throws IOException {
        send(ex, 404, error("NOT_FOUND", "No endpoint " + ex.getRequestMethod() + " " + ex.getRequestURI().getPath()));
    }

    private void vendorNotFound(HttpExchange ex, String id) throws IOException {
        send(ex, 404, error("VENDOR_NOT_FOUND", "No vendor with id " + id));
    }

    private static Map<String, Object> error(String code, String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("error", code);
        m.put("message", message);
        return m;
    }

    private static Map<String, Object> fieldError(String field, String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("field", field);
        m.put("message", message);
        return m;
    }

    private static Map<String, Object> validationError(List<Map<String, Object>> details) {
        Map<String, Object> m = error("VALIDATION_FAILED", details.size() + " field(s) are invalid");
        m.put("details", details);
        return m;
    }

    private static void send(HttpExchange ex, int status, Object body) throws IOException {
        if (body == null) {
            ex.sendResponseHeaders(status, -1);
            return;
        }
        byte[] bytes = Json.write(body).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }
}
