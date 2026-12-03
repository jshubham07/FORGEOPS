package com.shubham.forgeops.maintenance.infrastructure.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class JwtCookieBearerTokenResolver implements BearerTokenResolver
{
    private final String cookieName;
    public JwtCookieBearerTokenResolver(@Value("${forgeops.security.jwt.cookie-name:FORGEOPS_ACCESS}") String cookieName)
    {
        this.cookieName = cookieName;
    }
    @Override
    public String resolve(HttpServletRequest request)
    {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.regionMatches(true, 0, "Bearer ", 0, 7)) return header.substring(7).trim();
        if (request.getCookies() != null)
        {
            for (Cookie cookie : request.getCookies())
            {
                if (cookieName.equals(cookie.getName()) && StringUtils.hasText(cookie.getValue())) return cookie.getValue();
            }
        }
        return null;
    }
}
