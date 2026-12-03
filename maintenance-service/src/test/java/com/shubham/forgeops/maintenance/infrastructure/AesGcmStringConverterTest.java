package com.shubham.forgeops.maintenance.infrastructure;
import com.shubham.forgeops.maintenance.infrastructure.persistence.converter.AesGcmStringConverter;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;
class AesGcmStringConverterTest
{
    @Test
    void referenceEmailIsEncryptedAndRoundTrips()
    {
        var converter = new AesGcmStringConverter();
        ReflectionTestUtils.setField(converter, "encodedKey", Base64.getEncoder().encodeToString(new byte[32]));
        String encrypted = converter.convertToDatabaseColumn("worker@example.test");
        assertNotEquals("worker@example.test", encrypted);
        assertEquals("worker@example.test", converter.convertToEntityAttribute(encrypted));
    }
}
