package com.shubham.forgeops.auth.infrastructure;

import com.shubham.forgeops.auth.domain.exception.PasswordRecoveryDeliveryException;
import com.shubham.forgeops.auth.infrastructure.security.SmtpOtpDeliveryAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SmtpOtpDeliveryAdapterTest
{

    @Test
    void distinguishesSmtpAuthenticationFailuresFromMissingConfiguration()
    {
        JavaMailSender sender = mock(JavaMailSender.class);
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(sender);
        doThrow(new MailAuthenticationException("sensitive SMTP detail"))
                .when(sender)
                .send(any(SimpleMailMessage.class));

        SmtpOtpDeliveryAdapter adapter = new SmtpOtpDeliveryAdapter(
                provider,
                "smtp.gmail.com",
                "user@example.test",
                "unused-test-value",
                "user@example.test"
        );

        assertThrows(
                PasswordRecoveryDeliveryException.class,
                () -> adapter.sendOtp("user@example.test", "123456", Instant.now())
        );
    }

}
