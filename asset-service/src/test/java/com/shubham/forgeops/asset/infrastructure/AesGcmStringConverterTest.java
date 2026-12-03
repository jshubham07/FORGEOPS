package com.shubham.forgeops.asset.infrastructure;
import com.shubham.forgeops.asset.infrastructure.persistence.converter.AesGcmStringConverter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;
class AesGcmStringConverterTest
{
    @BeforeEach
    void setKey()
    {
        System.setProperty("forgeops.encryption.aes-key", Base64.getEncoder().encodeToString(new byte[32]));
    }
    @AfterEach
    void clearKey()
    {
        System.clearProperty("forgeops.encryption.aes-key");
    }
    @Test
    void serialNumberIsEncryptedAndRoundTrips()
    {
        var converter = new AesGcmStringConverter();
        String encrypted = converter.convertToDatabaseColumn("SERIAL-123");
        assertNotEquals("SERIAL-123", encrypted);
        assertEquals("SERIAL-123", converter.convertToEntityAttribute(encrypted));
    }
}
