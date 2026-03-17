package com.sg.threedsecure.webauth.util;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

@Component
public class SessionUtil {

    private static final String SESSION_TIMEOUT = "SESSION_TIMEOUT";
    private static final String USER_ID = "USER_ID";

    /**
     * Set user in session
     */
    public void setUser(HttpSession session, String userId) {
        session.setAttribute(USER_ID, userId);
    }

    /**
     * Get user from session
     */
    public String getUser(HttpSession session) {
        Object user = session.getAttribute(USER_ID);
        return user != null ? user.toString() : null;
    }

    /**
     * Set transaction data in session
     */
    public void setTransactionData(HttpSession session, String key, Object value) {
        session.setAttribute(key, value);
    }

    /**
     * Get transaction data from session
     */
    public Object getTransactionData(HttpSession session, String key) {
        return session.getAttribute(key);
    }

    /**
     * Clear session
     */
    public void clearSession(HttpSession session) {
        session.invalidate();
    }

    /**
     * Check if session is valid
     */
    public boolean isSessionValid(HttpSession session) {
        try {
            session.getCreationTime();
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    /**
     * Set session timeout
     */
    public void setSessionTimeout(HttpSession session, int timeoutInMinutes) {
        session.setMaxInactiveInterval(timeoutInMinutes * 60);
    }
}
