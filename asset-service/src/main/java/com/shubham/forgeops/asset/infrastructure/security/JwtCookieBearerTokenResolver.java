package com.shubham.forgeops.asset.infrastructure.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class JwtCookieBearerTokenResolver implements BearerTokenResolver
{
    private final String cookieName;

    public JwtCookieBearerTokenResolver(@org.springframework.beans.factory.annotation.Value("${forgeops.security.jwt.cookie-name:FORGEOPS_ACCESS}") String cookieName)
    {
        this.cookieName = cookieName;
    }

    @Override
    public String resolve(HttpServletRequest request)
    {
        String authorization = request.getHeader("Authorization");
        if (StringUtils.hasText(authorization) && authorization.regionMatches(true, 0, "Bearer ", 0, 7))
        {
            return authorization.substring(7).trim();
        }
        if (request.getCookies() != null)
        {
            for (Cookie cookie : request.getCookies())
            {
                if (cookieName.equals(cookie.getName()) && StringUtils.hasText(cookie.getValue()))
                {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}
