package com.filesecurity.core;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * AES-256 encryption and decryption engine for secure file processing.
 * Provides symmetric encryption for confidentiality and data protection.
 */
public class AES256Engine {
    private static final Logger logger = LoggerFactory.getLogger(AES256Engine.class);
    private static final String ALGORITHM = "AES";
    private static final int KEY_SIZE = 256;
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_BITS = 128;
    private final SecureRandom random = new SecureRandom();

    private SecretKey secretKey;

    /**
     * Initialize with a 256-bit secret key
     */
    public AES256Engine(byte[] keyBytes) {
        if (keyBytes.length != 32) {
            throw new IllegalArgumentException("Key must be 256 bits (32 bytes)");
        }
        this.secretKey = new SecretKeySpec(keyBytes, 0, keyBytes.length, ALGORITHM);
    }

    /**
     * Generate a new random 256-bit secret key
     */
    public static byte[] generateKeyBytes() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM);
        keyGen.init(KEY_SIZE);
        return keyGen.generateKey().getEncoded();
    }

    /**
     * Encrypt plain text
     */
    public String encrypt(String plainText) throws Exception {
        byte[] encrypted = seal(plainText.getBytes(StandardCharsets.UTF_8));
        logger.debug("Text encrypted successfully, {} bytes", encrypted.length);
        return Base64.getEncoder().encodeToString(encrypted);
    }

    /**
     * Decrypt encrypted text
     */
    public String decrypt(String encryptedText) throws Exception {
        byte[] decrypted = open(Base64.getDecoder().decode(encryptedText));
        logger.debug("Text decrypted successfully, {} bytes", decrypted.length);
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    /**
     * Encrypt file contents
     */
    public byte[] encryptFile(Path filePath) throws Exception {
        byte[] fileBytes = Files.readAllBytes(filePath);
        byte[] encrypted = seal(fileBytes);
        logger.info("File encrypted: {}, original: {} bytes, encrypted: {} bytes", 
                    filePath, fileBytes.length, encrypted.length);
        return encrypted;
    }

    /**
     * Decrypt file contents
     */
    public byte[] decryptFile(byte[] encryptedBytes) throws Exception {
        byte[] decrypted = open(encryptedBytes);
        logger.info("File decrypted successfully, {} bytes", decrypted.length);
        return decrypted;
    }

    /** AES-GCM with a fresh random IV; output is IV followed by ciphertext and tag. */
    private byte[] seal(byte[] plain) throws Exception {
        byte[] iv = new byte[IV_LENGTH];
        random.nextBytes(iv);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_BITS, iv));
        byte[] sealed = cipher.doFinal(plain);
        byte[] out = Arrays.copyOf(iv, IV_LENGTH + sealed.length);
        System.arraycopy(sealed, 0, out, IV_LENGTH, sealed.length);
        return out;
    }

    /** Reverses seal(); fails if the data was altered or the key is wrong. */
    private byte[] open(byte[] data) throws Exception {
        if (data.length < IV_LENGTH + TAG_BITS / 8) {
            throw new IllegalArgumentException("Encrypted data is too short");
        }
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKey,
                    new GCMParameterSpec(TAG_BITS, data, 0, IV_LENGTH));
        return cipher.doFinal(data, IV_LENGTH, data.length - IV_LENGTH);
    }

    /**
     * Get the secret key in encoded form
     */
    public byte[] getKeyBytes() {
        return secretKey.getEncoded();
    }
}
