package com.filesecurity.core;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Password-based file encryption. An encrypted file holds a random salt
 * followed by the AES-GCM output of AES256Engine. Existing files are never overwritten.
 */
public final class FileVault {
    private static final int SALT_LENGTH = 16;
    private static final int ITERATIONS = 600_000;
    private static final String SUFFIX = ".enc";

    private FileVault() {
    }

    public static Path encrypt(Path source, char[] password) throws Exception {
        Path target = source.resolveSibling(source.getFileName() + SUFFIX);
        requireAbsent(target);
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        byte[] sealed = engine(password, salt).encryptFile(source);
        byte[] out = Arrays.copyOf(salt, SALT_LENGTH + sealed.length);
        System.arraycopy(sealed, 0, out, SALT_LENGTH, sealed.length);
        return Files.write(target, out, StandardOpenOption.CREATE_NEW);
    }

    public static Path decrypt(Path source, char[] password) throws Exception {
        String name = source.getFileName().toString();
        if (!name.endsWith(SUFFIX) || name.length() == SUFFIX.length()) {
            throw new IllegalArgumentException("Choose a file ending in " + SUFFIX);
        }
        Path target = source.resolveSibling(name.substring(0, name.length() - SUFFIX.length()));
        requireAbsent(target);
        byte[] data = Files.readAllBytes(source);
        if (data.length <= SALT_LENGTH) {
            throw new IllegalArgumentException("Encrypted file is too short");
        }
        byte[] plain = engine(password, Arrays.copyOf(data, SALT_LENGTH))
                .decryptFile(Arrays.copyOfRange(data, SALT_LENGTH, data.length));
        return Files.write(target, plain, StandardOpenOption.CREATE_NEW);
    }

    private static void requireAbsent(Path target) throws IOException {
        if (Files.exists(target)) {
            throw new FileAlreadyExistsException(target.toString());
        }
    }

    private static AES256Engine engine(char[] password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, 256);
        try {
            return new AES256Engine(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded());
        } finally {
            spec.clearPassword();
        }
    }
}
