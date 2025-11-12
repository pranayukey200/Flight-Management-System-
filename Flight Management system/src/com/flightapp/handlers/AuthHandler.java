package com.flightapp.handlers;

import com.flightapp.dao.UserDAO;
import com.flightapp.models.User;
import com.flightapp.utils.SecureAuthUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

/**
 * Enhanced AuthHandler with secure token generation and password hashing
 */
public class AuthHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        System.out.println("[AuthHandler] " + exchange.getRequestMethod() + " " + exchange.getRequestURI());

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if ("/api/auth/login".equals(path) && "POST".equals(method)) {
                handleLogin(exchange);
            } else if ("/api/auth/register".equals(path) && "POST".equals(method)) {
                handleRegister(exchange);
            } else if ("/api/auth/logout".equals(path) && "POST".equals(method)) {
                handleLogout(exchange);
            } else {
                Utils.sendJson(exchange, 404, "{\"error\": \"Not found\"}");
            }
        } catch (Exception e) {
            System.out.println("[AuthHandler] Error: " + e.getMessage());
            e.printStackTrace();
            Utils.sendJson(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        String body = Utils.readBody(exchange);
        System.out.println("[AuthHandler] Login request body: " + body);

        java.util.Map<String, String> params = Utils.parseForm(body);
        String email = params.get("email");
        String password = params.get("password");
        String userType = params.get("userType"); // admin or user

        if (email == null || password == null || email.isEmpty() || password.isEmpty()) {
            Utils.sendJson(exchange, 400, "{\"error\": \"Email and password required\"}");
            return;
        }

        try {
            User user = UserDAO.authenticate(email, password);
            if (user != null) {
                System.out.println("[AuthHandler] Login successful for user: " + user.email);

                // Generate secure token
                String token = SecureAuthUtil.createSessionToken(
                        user.id, user.email, user.userType, user.fullName);

                String response = String.format(
                        "{\"success\": true, \"token\": \"%s\", \"userId\": %d, \"email\": \"%s\", \"fullName\": \"%s\", \"userType\": \"%s\"}",
                        token, user.id, user.email, user.fullName, user.userType);
                Utils.sendJson(exchange, 200, response);
            } else {
                System.out.println("[AuthHandler] Login failed: invalid credentials");
                Utils.sendJson(exchange, 401, "{\"error\": \"Invalid email or password\"}");
            }
        } catch (Exception e) {
            System.out.println("[AuthHandler] Login error: " + e.getMessage());
            Utils.sendJson(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    private void handleRegister(HttpExchange exchange) throws IOException {
        String body = Utils.readBody(exchange);
        System.out.println("[AuthHandler] Register request body: " + body);

        java.util.Map<String, String> params = Utils.parseForm(body);
        String email = params.get("email");
        String password = params.get("password");
        String fullName = params.get("fullName");

        if (email == null || password == null || fullName == null ||
                email.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            Utils.sendJson(exchange, 400, "{\"error\": \"All fields are required\"}");
            return;
        }

        if (password.length() < 6) {
            Utils.sendJson(exchange, 400, "{\"error\": \"Password must be at least 6 characters\"}");
            return;
        }

        try {
            // DO NOT hash here; let UserDAO handle password hashing
            User user = UserDAO.register(email, password, fullName);
            System.out.println("[AuthHandler] Registration successful for user: " + user.email);

            // Generate token
            String token = SecureAuthUtil.createSessionToken(
                    user.id, user.email, user.userType, user.fullName);

            String response = String.format(
                    "{\"success\": true, \"token\": \"%s\", \"userId\": %d, \"email\": \"%s\", \"fullName\": \"%s\", \"userType\": \"%s\"}",
                    token, user.id, user.email, user.fullName, user.userType);
            Utils.sendJson(exchange, 201, response);
        } catch (Exception e) {
            System.out.println("[AuthHandler] Registration error: " + e.getMessage());
            String errorMsg = e.getMessage();
            if (errorMsg.contains("already exists")) {
                Utils.sendJson(exchange, 409, "{\"error\": \"Email already registered\"}");
            } else {
                Utils.sendJson(exchange, 500, "{\"error\": \"" + errorMsg + "\"}");
            }
        }
    }

    private void handleLogout(HttpExchange exchange) throws IOException {
        System.out.println("[AuthHandler] Logout request");
        String body = Utils.readBody(exchange);
        java.util.Map<String, String> params = Utils.parseForm(body);
        String token = params.get("token");

        if (token != null && !token.isEmpty()) {
            SecureAuthUtil.revokeSessionToken(token);
        }

        Utils.sendJson(exchange, 200, "{\"success\": true, \"message\": \"Logged out successfully\"}");
    }
}
