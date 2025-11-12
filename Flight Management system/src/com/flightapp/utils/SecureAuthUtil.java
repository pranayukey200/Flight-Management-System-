package com.flightapp.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Collection;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Secure Auth Utility — JWT-like token generation, password hashing, session
 * management
 * (Simplified JWT without external libraries for compatibility)
 */
public class SecureAuthUtil {

    // In-memory session store (in production, use database or Redis)
    private static final Map<String, SessionInfo> sessions = new ConcurrentHashMap<>();
    private static final String SECRET_KEY = "SkyBook-Secret-Key-2025-Change-In-Production";
    // optional map to store short-lived 2FA codes for admins (in-memory demo only)
    private static final Map<Long, TwoFactor> twoFactorMap = new ConcurrentHashMap<>();

    public static class SessionInfo {
        public long userId;
        public String email;
        public String userType; // "admin" or "user"
        public String fullName;
        public long issuedAt;
        public long expiresAt;

        public SessionInfo(long userId, String email, String userType, String fullName) {
            this.userId = userId;
            this.email = email;
            this.userType = userType;
            this.fullName = fullName;
            this.issuedAt = System.currentTimeMillis();
            this.expiresAt = issuedAt + (24 * 60 * 60 * 1000); // 24-hour expiry
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }

    private static class TwoFactor {
        public final String code;
        public final long expiresAt;

        public TwoFactor(String code, long ttlMillis) {
            this.code = code;
            this.expiresAt = System.currentTimeMillis() + ttlMillis;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }

    /**
     * Hash password using SHA-256 (in production, use bcrypt or Argon2)
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    /**
     * Verify password against hash
     */
    public static boolean verifyPassword(String password, String hash) {
        return hashPassword(password).equals(hash);
    }

    /**
     * Create a session token (simplified JWT-like)
     */
    public static String createSessionToken(long userId, String email, String userType, String fullName) {
        SessionInfo session = new SessionInfo(userId, email, userType, fullName);
        String tokenId = UUID.randomUUID().toString();
        // store session by tokenId
        sessions.put(tokenId, session);
        // produce signed token: tokenId.signature
        String sig = hmacSha256(tokenId, SECRET_KEY);
        return tokenId + "." + sig;
    }

    /**
     * Validate and retrieve session
     */
    public static SessionInfo validateSessionToken(String token) {
        if (token == null || token.isEmpty())
            return null;
        // token format: tokenId.signature
        String[] parts = token.split("\\.");
        if (parts.length != 2)
            return null;
        String tokenId = parts[0];
        String signature = parts[1];
        // verify signature
        String expected = hmacSha256(tokenId, SECRET_KEY);
        if (!constantTimeEquals(expected, signature))
            return null;
        SessionInfo session = sessions.get(tokenId);
        if (session == null || session.isExpired()) {
            sessions.remove(tokenId);
            return null;
        }
        return session;
    }

    /**
     * Revoke session (logout)
     */
    public static void revokeSessionToken(String token) {
        if (token == null)
            return;
        String[] parts = token.split("\\.");
        if (parts.length == 0)
            return;
        String tokenId = parts[0];
        sessions.remove(tokenId);
    }

    /**
     * Get all active sessions (for admin)
     */
    public static Collection<SessionInfo> getAllSessions() {
        return sessions.values();
    }

    /**
     * Refresh session expiry (extend by given millis). Returns true if refreshed.
     */
    public static boolean refreshSessionToken(String token, long extendMillis) {
        SessionInfo s = validateSessionToken(token);
        if (s == null)
            return false;
        s.expiresAt = System.currentTimeMillis() + extendMillis;
        return true;
    }

    // --- 2FA helpers (demo) ---
    public static String generate2FACode(long userId, long ttlMillis) {
        String code = String.valueOf(100000 + new Random().nextInt(900000));
        twoFactorMap.put(userId, new TwoFactor(code, ttlMillis));
        return code;
    }

    public static boolean verify2FACode(long userId, String code) {
        TwoFactor t = twoFactorMap.get(userId);
        if (t == null)
            return false;
        if (t.isExpired()) {
            twoFactorMap.remove(userId);
            return false;
        }
        boolean ok = t.code.equals(code);
        if (ok)
            twoFactorMap.remove(userId);
        return ok;
    }

    // HMAC-SHA256 helper
    private static String hmacSha256(String data, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec spec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(spec);
            byte[] sig = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(sig);
        } catch (Exception e) {
            throw new RuntimeException("HMAC generation failed", e);
        }
    }

    // constant time equals to mitigate timing attacks
    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null)
            return false;
        byte[] A = a.getBytes(StandardCharsets.UTF_8);
        byte[] B = b.getBytes(StandardCharsets.UTF_8);
        if (A.length != B.length)
            return false;
        int res = 0;
        for (int i = 0; i < A.length; i++)
            res |= A[i] ^ B[i];
        return res == 0;
    }
}
