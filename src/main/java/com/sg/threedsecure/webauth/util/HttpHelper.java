package com.sg.threedsecure.webauth.util;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class HttpHelper {

    /**
     * Build form data map for POST requests
     */
    public Map<String, String> buildFormData(String... params) {
        Map<String, String> formData = new HashMap<>();
        
        // Ensure even number of params (key-value pairs)
        if (params.length % 2 == 0) {
            for (int i = 0; i < params.length; i += 2) {
                formData.put(params[i], params[i + 1]);
            }
        }
        
        return formData;
    }

    /**
     * Build query string from parameters
     */
    public String buildQueryString(Map<String, String> params) {
        StringBuilder query = new StringBuilder();
        
        params.forEach((key, value) -> {
            if (query.length() > 0) {
                query.append("&");
            }
            query.append(key).append("=").append(urlEncode(value));
        });
        
        return query.toString();
    }

    /**
     * Simple URL encoding
     */
    private String urlEncode(String value) {
        try {
            return java.net.URLEncoder.encode(value, "UTF-8");
        } catch (Exception e) {
            return value;
        }
    }

    /**
     * Get parameter from URL
     */
    public String getParameter(String url, String paramName) {
        String[] params = url.split("\\?");
        if (params.length > 1) {
            String[] pairs = params[1].split("&");
            for (String pair : pairs) {
                String[] keyValue = pair.split("=");
                if (keyValue.length > 1 && keyValue[0].equals(paramName)) {
                    try {
                        return java.net.URLDecoder.decode(keyValue[1], "UTF-8");
                    } catch (Exception e) {
                        return keyValue[1];
                    }
                }
            }
        }
        return null;
    }
}
