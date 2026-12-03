package com.shubham.forgeops.maintenance.infrastructure.persistence.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.crypto.Cipher;
import org.springframework.beans.factory.annotation.Value;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

@Converter
public class AesGcmStringConverter implements AttributeConverter<String, String>
{
    private static final Logger LOGGER = LoggerFactory.getLogger(AesGcmStringConverter.class);
    @Value("${forgeops.encryption.aes-key}")
    private String encodedKey;
    private static final int NONCE_SIZE = 12;
    private static final SecureRandom RANDOM = new SecureRandom();
    @Override
    public String convertToDatabaseColumn(String value)
    {
        if (value == null) return null;
        try
        {
            byte[] nonce = new byte[NONCE_SIZE];
            RANDOM.nextBytes(nonce);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(loadKey(), "AES"), new GCMParameterSpec(128, nonce));
            byte[] encrypted = cipher.doFinal(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            byte[] output = Arrays.copyOf(nonce, nonce.length + encrypted.length);
            System.arraycopy(encrypted, 0, output, nonce.length, encrypted.length);
            return "v1:" + Base64.getEncoder().encodeToString(output);
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Unable to encrypt the technician reference email.", exception);
        }
    }
    @Override
    public String convertToEntityAttribute(String value)
    {
        if (value == null) return null;
        if (!value.startsWith("v1:")) throw new IllegalStateException("Unrecognized encrypted technician email format.");
        try
        {
            byte[] input = Base64.getDecoder().decode(value.substring(3));
            if (input.length <= NONCE_SIZE) throw new IllegalArgumentException("Encrypted field is incomplete.");
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(loadKey(), "AES"), new GCMParameterSpec(128, Arrays.copyOfRange(input, 0, NONCE_SIZE)));
            return new String(cipher.doFinal(Arrays.copyOfRange(input, NONCE_SIZE, input.length)), java.nio.charset.StandardCharsets.UTF_8);
        }
        catch (Exception exception)
        {
            LOGGER.error(
                    "Technician reference email decryption failed; causeType={}",
                    exception.getClass().getSimpleName()
            );
            throw new IllegalStateException(
                    "Unable to decrypt the technician reference email. Check MAINTENANCE_FIELD_ENCRYPTION_KEY.",
                    exception
            );
        }
    }
    private byte[] loadKey()
    {
        if (encodedKey == null || encodedKey.isBlank())
        {
            throw new IllegalStateException(
                    "forgeops.encryption.aes-key is required."
            );
        }

        byte[] key = Base64.getDecoder().decode(encodedKey.trim());

        if (key.length != 32)
        {
            throw new IllegalStateException(
                    "Encryption key must decode to exactly 32 bytes."
            );
        }

        return key;
    }
}
