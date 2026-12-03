package com.shubham.forgeops.auth.infrastructure.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.stereotype.Component;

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
        Cookie[] cookies = request.getCookies();
        if (cookies == null)
        {
            return null;
        }

        for (Cookie cookie : cookies)
        {
            if (cookieName.equals(cookie.getName()))
            {
                return cookie.getValue();
            }
        }
        return null;
    }

}
