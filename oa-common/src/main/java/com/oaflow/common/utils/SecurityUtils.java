package com.oaflow.common.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import com.oaflow.common.constants.Constants;

public class SecurityUtils {

    public static Long getCurrentUserId() {
        String token = getToken();
        if (token == null) return null;
        return JwtUtils.getUserId(token);
    }

    public static String getCurrentUsername() {
        String token = getToken();
        if (token == null) return null;
        return JwtUtils.getUsername(token);
    }

    public static String getToken() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) return null;
        HttpServletRequest request = attributes.getRequest();
        String header = request.getHeader(Constants.TOKEN_HEADER);
        if (header != null && header.startsWith(Constants.TOKEN_PREFIX)) {
            return header.substring(Constants.TOKEN_PREFIX.length());
        }
        return null;
    }
}
