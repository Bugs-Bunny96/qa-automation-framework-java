package org.example.util;

import com.microsoft.playwright.Page;
import org.json.JSONObject;

import java.util.regex.Pattern;

public final class AuthSessionVerifier {

    private AuthSessionVerifier() {
    }

    private static final String PERSIST_AUTH_KEY = "persist:auth";
    private static final Pattern JWT_REGEX =
            Pattern.compile("^[A-Za-z0-9-_]+\\.[A-Za-z0-9-_]+\\.[A-Za-z0-9-_]+$");

    public static boolean isAuthenticated(Page page) {
        String raw = (String) page.evaluate("key => localStorage.getItem(key)", PERSIST_AUTH_KEY);
        return isAuthenticatedRaw(raw);
    }

    public static boolean isAuthenticatedRaw(String raw) {
        if (raw == null || raw.isBlank()) return false;

        try {
            JSONObject obj = new JSONObject(raw);

            Object isAuthField = obj.opt("isAuthenticated");
            if (Boolean.TRUE.equals(isAuthField)) return true;
            if (isAuthField instanceof String && "true".equalsIgnoreCase((String) isAuthField)) return true;

            String token = obj.optString("token", null);
            if (token != null && !"null".equals(token)) {
                String t = token.trim();
                if (JWT_REGEX.matcher(t).matches()) return true;
            }
        } catch (Exception ignore) {
            return false;
        }
        return false;
    }
}
