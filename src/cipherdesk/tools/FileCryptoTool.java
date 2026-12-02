package cipherdesk.tools;

import cipherdesk.core.BaseTool;
import cipherdesk.core.ToolInput;
import cipherdesk.core.ToolResult;
import cipherdesk.exceptions.CryptoOperationException;
import cipherdesk.exceptions.FileAccessException;
import cipherdesk.exceptions.InvalidInputException;
import cipherdesk.exceptions.ToolException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;

/**
 * Encrypts or decrypts a file with AES-256 (CBC mode).
 * The key is made from the password with PBKDF2, using a random salt.
 * Output file layout: [16-byte salt][16-byte IV][encrypted data].
 * A small marker is encrypted together with the data, so a wrong
 * password is always detected.
 * option = "ENCRYPT" or "DECRYPT".
 */
public class FileCryptoTool extends BaseTool {

    private static final int SALT_LENGTH = 16;
    private static final int IV_LENGTH = 16;
    private static final int ITERATIONS = 65536;
    private static final int KEY_BITS = 256;
    private static final byte[] MARKER = {'C', 'D', 'S', 'K'};

    private final SecureRandom random = new SecureRandom();

    public FileCryptoTool() {
        super("File Encryptor", "Encrypts or decrypts a file with AES-256 using a password.");
    }

    @Override
    protected void validate(ToolInput input) throws ToolException {
        String option = input.getOption();
        if (option == null || !(option.equals("ENCRYPT") || option.equals("DECRYPT"))) {
            throw new InvalidInputException("Choose Encrypt or Decrypt.");
        }
        String password = input.getPassword();
        if (password == null || password.isEmpty()) {
            throw new InvalidInputException("Please enter a password.");
        }
        String path = input.getFilePath();
        if (path == null || path.trim().isEmpty()) {
            throw new InvalidInputException("Please choose a file.");
        }
        File file = new File(path);
        if (!file.exists() || !file.isFile()) {
            throw new FileAccessException("File not found: " + path);
        }
    }

    @Override
    protected ToolResult execute(ToolInput input) throws ToolException {
        File source = new File(input.getFilePath());
        char[] password = input.getPassword().toCharArray();
        try {
            byte[] data = Files.readAllBytes(source.toPath());
            if (input.getOption().equals("ENCRYPT")) {
                File target = new File(source.getPath() + ".enc");
                Files.write(target.toPath(), encrypt(data, password));
                return new ToolResult(true, "Encrypted successfully.\nSaved as: " + target.getPath());
            } else {
                File target = new File(decryptedName(source));
                Files.write(target.toPath(), decrypt(data, password));
                return new ToolResult(true, "Decrypted successfully.\nSaved as: " + target.getPath());
            }
        } catch (IOException e) {
            throw new FileAccessException("Could not read or write the file: " + e.getMessage(), e);
        }
    }

    /** test.txt.enc becomes test.txt.dec; any other name just gets .dec added. */
    private static String decryptedName(File source) {
        String path = source.getPath();
        if (path.endsWith(".enc")) {
            path = path.substring(0, path.length() - 4);
        }
        return path + ".dec";
    }

    private byte[] encrypt(byte[] data, char[] password) throws CryptoOperationException {
        try {
            byte[] salt = new byte[SALT_LENGTH];
            byte[] iv = new byte[IV_LENGTH];
            random.nextBytes(salt);
            random.nextBytes(iv);

            byte[] plain = new byte[MARKER.length + data.length];
            System.arraycopy(MARKER, 0, plain, 0, MARKER.length);
            System.arraycopy(data, 0, plain, MARKER.length, data.length);

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, deriveKey(password, salt), new IvParameterSpec(iv));
            byte[] encrypted = cipher.doFinal(plain);

            byte[] out = new byte[SALT_LENGTH + IV_LENGTH + encrypted.length];
            System.arraycopy(salt, 0, out, 0, SALT_LENGTH);
            System.arraycopy(iv, 0, out, SALT_LENGTH, IV_LENGTH);
            System.arraycopy(encrypted, 0, out, SALT_LENGTH + IV_LENGTH, encrypted.length);
            return out;
        } catch (GeneralSecurityException e) {
            throw new CryptoOperationException("Encryption failed: " + e.getMessage(), e);
        }
    }

    private byte[] decrypt(byte[] file, char[] password) throws CryptoOperationException {
        if (file.length < SALT_LENGTH + IV_LENGTH + 16) {
            throw new CryptoOperationException("This file is not a CipherDesk encrypted file.");
        }
        try {
            byte[] salt = Arrays.copyOfRange(file, 0, SALT_LENGTH);
            byte[] iv = Arrays.copyOfRange(file, SALT_LENGTH, SALT_LENGTH + IV_LENGTH);
            byte[] encrypted = Arrays.copyOfRange(file, SALT_LENGTH + IV_LENGTH, file.length);

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, deriveKey(password, salt), new IvParameterSpec(iv));
            byte[] plain = cipher.doFinal(encrypted);

            if (plain.length < MARKER.length
                    || !Arrays.equals(Arrays.copyOfRange(plain, 0, MARKER.length), MARKER)) {
                throw new CryptoOperationException("Wrong password or the file is corrupted.");
            }
            return Arrays.copyOfRange(plain, MARKER.length, plain.length);
        } catch (BadPaddingException e) {
            throw new CryptoOperationException("Wrong password or the file is corrupted.", e);
        } catch (GeneralSecurityException e) {
            throw new CryptoOperationException("Decryption failed: " + e.getMessage(), e);
        }
    }

    /** Turns the password into a 256-bit AES key (PBKDF2 with HMAC-SHA256). */
    private SecretKey deriveKey(char[] password, byte[] salt) throws GeneralSecurityException {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] key = factory.generateSecret(new PBEKeySpec(password, salt, ITERATIONS, KEY_BITS)).getEncoded();
        return new SecretKeySpec(key, "AES");
    }
} 