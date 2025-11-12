package com.flightapp;

import com.flightapp.handlers.AuthHandler;
import com.flightapp.handlers.BookingHandler;
import com.flightapp.handlers.FlightHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws IOException {
        // Allow overriding DB credentials via args: jdbcUrl user pass
        if (args.length >= 3) {
            Database.setCredentials(args[0], args[1], args[2]);
            System.out.println("DEBUG: Using custom database credentials");
        }

        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/auth", new AuthHandler());
        server.createContext("/api/flights", new FlightHandler());
        server.createContext("/api/bookings", new BookingHandler());

        // Route that lists all available static web pages in `web/` and `frontend/`
        server.createContext("/all-pages", exchange -> {
            try {
                Path webBase = Paths.get("web").toAbsolutePath().normalize();
                Path frontendBase = Paths.get("frontend").toAbsolutePath().normalize();

                StringBuilder sb = new StringBuilder();
                sb.append("<!doctype html><html><head><meta charset=\"utf-8\"><title>All Pages</title>");
                sb.append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><style>body{font-family:system-ui,Segoe UI,Arial;padding:18px}ul{line-height:1.6}</style></head><body>");
                sb.append("<h1>All Web Pages</h1>");

                // list web/ HTML files
                sb.append("<h2>web/</h2><ul>");
                if (Files.exists(webBase)) {
                    Files.walk(webBase, 2)
                            .filter(p -> !Files.isDirectory(p))
                            .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".html") || p.getFileName().toString().toLowerCase().endsWith(".htm"))
                            .forEach(p -> {
                                try {
                                    Path rel = webBase.relativize(p);
                                    String href = "/" + rel.toString().replace('\\', '/');
                                    sb.append("<li><a href=\"").append(href).append("\">" ).append(href).append("</a></li>");
                                } catch (Exception ignored) {
                                }
                            });
                } else {
                    sb.append("<li><em>web/ not found</em></li>");
                }
                sb.append("</ul>");

                // list frontend/ HTML files
                sb.append("<h2>frontend/</h2><ul>");
                if (Files.exists(frontendBase)) {
                    Files.walk(frontendBase, 2)
                            .filter(p -> !Files.isDirectory(p))
                            .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".html") || p.getFileName().toString().toLowerCase().endsWith(".htm"))
                            .forEach(p -> {
                                try {
                                    Path rel = frontendBase.relativize(p);
                                    String href = "/frontend/" + rel.toString().replace('\\', '/');
                                    sb.append("<li><a href=\"").append(href).append("\">" ).append(href).append("</a></li>");
                                } catch (Exception ignored) {
                                }
                            });
                } else {
                    sb.append("<li><em>frontend/ not found</em></li>");
                }
                sb.append("</ul>");

                sb.append("<p class=\"note\">Tip: open this page at <strong>/all-pages</strong>.</p>");
                sb.append("</body></html>");

                byte[] bytes = sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
                exchange.close();
            } catch (Exception e) {
                try {
                    exchange.sendResponseHeaders(500, -1);
                    exchange.close();
                } catch (IOException ex) {
                    // ignore
                }
            }
        });

        // static file handler for web/
        server.createContext("/", exchange -> {
            try {
                String path = exchange.getRequestURI().getPath();
                if (path.equals("/"))
                    path = "/portal.html";
                Path base = Paths.get("web").toAbsolutePath();
                String rel = path.startsWith("/") ? path.substring(1) : path;
                Path resolved = base.resolve(rel).normalize();

                if (!resolved.startsWith(base) || !Files.exists(resolved)) {
                    exchange.sendResponseHeaders(404, -1);
                    exchange.close();
                    return;
                }

                String ctype = Files.probeContentType(resolved);
                if (ctype == null)
                    ctype = "application/octet-stream";
                byte[] bytes = Files.readAllBytes(resolved);
                exchange.getResponseHeaders().set("Content-Type", ctype + "; charset=utf-8");
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
                exchange.close();
            } catch (Exception e) {
                try {
                    exchange.sendResponseHeaders(500, -1);
                    exchange.close();
                } catch (IOException ex) {
                    // ignore
                }
            }
        });

        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("✅ Server started at http://localhost:" + port);
        System.out.println("📁 Serving web/ for static files");
        System.out.println("🔌 API endpoints: /api/flights and /api/bookings");
    }
}
