package com.shubham.forgeops.auth.infrastructure;

import com.shubham.forgeops.auth.infrastructure.security.OtpHashAdapter;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OtpHashAdapterTest
{

    private final String validPepper = Base64.getEncoder().encodeToString(new byte[32]);

    @Test
    void hashesAndVerifiesOtpWithoutStoringPlaintext()
    {
        OtpHashAdapter adapter = new OtpHashAdapter(validPepper);
        String otp = "123456";
        String hash = adapter.hash(otp);

        assertTrue(adapter.isConfigured());
        assertFalse(hash.equals(otp));
        assertTrue(adapter.matches(otp, hash));
        assertFalse(adapter.matches("654321", hash));
    }

    @Test
    void rejectsMissingOrShortPepperAtConstruction()
    {
        assertThrows(IllegalStateException.class, () -> new OtpHashAdapter(""));
        assertThrows(
                IllegalStateException.class,
                () -> new OtpHashAdapter(Base64.getEncoder().encodeToString(new byte[16]))
        );
        assertThrows(IllegalStateException.class, () -> new OtpHashAdapter("not-base64"));
    }

}
