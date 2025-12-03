package com.saas.sso;

import com.saas.sso.service.EncryptionService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EncryptionServiceTest {

    private final EncryptionService encryptionService = 
        new EncryptionService("test-encryption-key-32-chars-long");

    @Test
    void encrypt_ShouldProduceDifferentOutput() {
        String plaintext = "secret-data";
        
        String encrypted1 = encryptionService.encrypt(plaintext);
        String encrypted2 = encryptionService.encrypt(plaintext);
        
        assertNotEquals(encrypted1, encrypted2);
        assertNotEquals(plaintext, encrypted1);
    }

    @Test
    void decrypt_ShouldReturnOriginalText() {
        String original = "my-secret-client-id";
        
        String encrypted = encryptionService.encrypt(original);
        String decrypted = encryptionService.decrypt(encrypted);
        
        assertEquals(original, decrypted);
    }

    @Test
    void encryptDecrypt_WithSpecialCharacters_ShouldWork() {
        String original = "p@$$w0rd!@#$%^&*()_+{}|:<>?";
        
        String encrypted = encryptionService.encrypt(original);
        String decrypted = encryptionService.decrypt(encrypted);
        
        assertEquals(original, decrypted);
    }

    @Test
    void encryptDecrypt_WithUnicode_ShouldWork() {
        String original = "密码测试 🔐 тест";
        
        String encrypted = encryptionService.encrypt(original);
        String decrypted = encryptionService.decrypt(encrypted);
        
        assertEquals(original, decrypted);
    }
}

