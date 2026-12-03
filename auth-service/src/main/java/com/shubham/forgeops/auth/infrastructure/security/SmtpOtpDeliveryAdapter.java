package com.shubham.forgeops.auth.infrastructure.security;

import com.shubham.forgeops.auth.application.port.out.OtpDeliveryPort;
import com.shubham.forgeops.auth.domain.exception.PasswordRecoveryDeliveryException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class SmtpOtpDeliveryAdapter implements OtpDeliveryPort
{

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final String smtpHost;
    private final String smtpUsername;
    private final String smtpPassword;
    private final String fromAddress;

    public SmtpOtpDeliveryAdapter(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${spring.mail.host:}") String smtpHost,
            @Value("${spring.mail.username:}") String smtpUsername,
            @Value("${spring.mail.password:}") String smtpPassword,
            @Value("${forgeops.recovery.mail-from:}") String fromAddress
    )
    {
        this.mailSenderProvider = mailSenderProvider;
        this.smtpHost = smtpHost;
        this.smtpUsername = smtpUsername;
        this.smtpPassword = smtpPassword;
        this.fromAddress = fromAddress;
    }

    @Override
    public boolean isConfigured()
    {
        return !smtpHost.isBlank() && !smtpUsername.isBlank() && !smtpPassword.isBlank() &&
                !fromAddress.isBlank() && mailSenderProvider.getIfAvailable() != null;
    }

    @Override
    public void sendOtp(String email, String otp, Instant expiresAt)
    {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (!isConfigured() || mailSender == null)
        {
            throw new IllegalStateException("SMTP settings are required to send a password recovery code.");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(email);
        message.setSubject("FORGEOPS password recovery code");
        message.setText("Your password recovery code is " + otp + ". It expires at " + expiresAt + ". " +
                "If you did not request a password change, you can ignore this email.");
        try
        {
            mailSender.send(message);
        }
        catch (MailException exception)
        {
            throw new PasswordRecoveryDeliveryException(exception);
        }
    }

}
