package com.shubham.forgeops.maintenance.web.controller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class WebPageController
{
    private final boolean googleEnabled;
    public WebPageController(@Value("${forgeops.oauth2.google.enabled:false}") boolean googleEnabled)
    {
        this.googleEnabled = googleEnabled;
    }
    @GetMapping("/")
    public String home(@AuthenticationPrincipal Jwt jwt)
    {
        if (jwt == null) return "redirect:/login";
        return dashboard(jwt.getClaimAsString("role"));
    }
    @GetMapping("/login")
    public String login(Model model)
    {
        model.addAttribute("googleEnabled", googleEnabled);
        return "login";
    }
    @GetMapping("/forgot-password")
    public String forgotPassword()
    {
        return "forgot-password";
    }
    @GetMapping("/reset-password")
    public String resetPassword()
    {
        return "forgot-password";
    }
    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public String admin(@AuthenticationPrincipal Jwt jwt, Model model)
    {
        model.addAttribute("displayName", displayName(jwt));
        return "admin-dashboard";
    }
    @GetMapping("/manager/dashboard")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public String manager(@AuthenticationPrincipal Jwt jwt, Model model)
    {
        model.addAttribute("displayName", displayName(jwt));
        return "manager-dashboard";
    }
    @GetMapping("/technician/dashboard")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public String technician(@AuthenticationPrincipal Jwt jwt, Model model)
    {
        model.addAttribute("displayName", displayName(jwt));
        return "technician-dashboard";
    }
    private static String dashboard(String role)
    {
        return switch (role == null ? "" : role)
        {
            case "ADMIN" -> "redirect:/admin/dashboard";
            case "MAINTENANCE_MANAGER" -> "redirect:/manager/dashboard";
            case "TECHNICIAN" -> "redirect:/technician/dashboard";
            default -> "redirect:/login";
        };
    }
    private static String displayName(Jwt jwt)
    {
        String value = jwt.getClaimAsString("displayName");
        return value == null || value.isBlank() ? jwt.getClaimAsString("email") : value;
    }
}

