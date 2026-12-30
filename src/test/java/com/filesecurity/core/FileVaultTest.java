package com.filesecurity.core;

import static org.junit.Assert.*;

import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Test;

public class FileVaultTest {
    private static Path sample() throws Exception {
        Path file = Files.createTempDirectory("vault").resolve("note.txt");
        Files.write(file, "secret".getBytes("UTF-8"));
        return file;
    }

    @Test
    public void encryptsAndDecrypts() throws Exception {
        Path file = sample();
        Path encrypted = FileVault.encrypt(file, "passphrase1".toCharArray());
        Files.delete(file);
        Path restored = FileVault.decrypt(encrypted, "passphrase1".toCharArray());
        assertEquals("secret", new String(Files.readAllBytes(restored), "UTF-8"));
    }

    @Test(expected = javax.crypto.AEADBadTagException.class)
    public void rejectsWrongPassword() throws Exception {
        Path file = sample();
        Path encrypted = FileVault.encrypt(file, "passphrase1".toCharArray());
        Files.delete(file);
        FileVault.decrypt(encrypted, "passphrase2".toCharArray());
    }

    @Test(expected = FileAlreadyExistsException.class)
    public void neverOverwrites() throws Exception {
        Path file = sample();
        Path encrypted = FileVault.encrypt(file, "passphrase1".toCharArray());
        FileVault.decrypt(encrypted, "passphrase1".toCharArray());
    }
}
