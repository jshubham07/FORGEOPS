package com.shubham.forgeops.auth.infrastructure;
import com.shubham.forgeops.auth.infrastructure.persistence.converter.AesGcmStringConverter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;
class AesGcmStringConverterTest
{
    private final AesGcmStringConverter converter = new AesGcmStringConverter();
    @BeforeEach
    void setKey()
    {
        byte[] key = new byte[32];
        for (int i = 0; i < key.length; i++) key[i] = (byte) i;
        System.setProperty("forgeops.encryption.aes-key", Base64.getEncoder().encodeToString(key));
    }
    @AfterEach
    void clearKey()
    {
        System.clearProperty("forgeops.encryption.aes-key");
    }
    @Test
    void encryptsWithRandomNonceAndAuthenticatesCiphertext()
    {
        String first = converter.convertToDatabaseColumn("Shubham Jadhav");
        String second = converter.convertToDatabaseColumn("Shubham Jadhav");
        assertTrue(first.startsWith("v1:"));
        assertNotEquals("Shubham Jadhav", first);
        assertNotEquals(first, second);
        assertEquals("Shubham Jadhav", converter.convertToEntityAttribute(first));
        String tampered = first.substring(0, first.length() - 2) + "AA";
        assertThrows(IllegalStateException.class, () -> converter.convertToEntityAttribute(tampered));
    }
}
