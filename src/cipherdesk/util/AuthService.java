package cipherdesk.util;

import cipherdesk.exceptions.CryptoOperationException;
import cipherdesk.exceptions.FileAccessException;
import cipherdesk.exceptions.InvalidInputException;
import cipherdesk.exceptions.ToolException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * AuthService protects CipherDesk with a master password.
 * The password itself is NEVER saved. Instead, the file users.dat stores:
 *   - a random "salt" (random bytes that make every saved hash unique), and
 *   - the SHA-256 hash of (salt + password).
 * To log in, we hash the typed password with the same salt and compare the two hashes.
 * Both values are saved as Base64 text on one line, like this:  salt:hash
 */
public class AuthService {

    // The file where the salt and hash are stored
    private static final Path USER_FILE = Paths.get("users.dat");

    // The shortest password we accept
    private static final int MIN_PASSWORD_LENGTH = 6;

    // How many random bytes go into the salt (16 bytes = 128 bits)
    private static final int SALT_LENGTH = 16;

    /**
     * @return true if no master password has been set yet (users.dat does not exist)
     */
    public boolean isFirstRun() {
        return !Files.exists(USER_FILE);
    }

    /**
     * Sets the master password: makes a new random salt, hashes the password
     * and saves "salt:hash" to users.dat.
     * @throws InvalidInputException if the password is empty or shorter than 6 characters
     * @throws ToolException if hashing or saving fails
     */
    public void register(String password) throws ToolException {
        // 1. Check the password is acceptable
        if (password == null || password.isEmpty()) {
            throw new InvalidInputException("Password cannot be empty.");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new InvalidInputException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters long.");
        }

        // 2. Make a random salt using Java's secure random number generator
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        // 3. Hash the salt + password
        byte[] hash = hashPassword(salt, password);

        // 4. Turn both into text (Base64) and save them on one line: salt:hash
        Base64.Encoder encoder = Base64.getEncoder();
        String line = encoder.encodeToString(salt) + ":" + encoder.encodeToString(hash);
        try {
            Files.writeString(USER_FILE, line, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new FileAccessException("Could not save the master password file.", e);
        }
    }

    /**
     * Checks a typed password against the saved one.
     * @return true only if the password is correct
     * @throws FileAccessException if users.dat is missing, unreadable or damaged
     * @throws ToolException if hashing fails
     */
    public boolean login(String password) throws ToolException {
        // An empty password can never be correct
        if (password == null || password.isEmpty()) {
            return false;
        }
        // Nobody has registered yet, so there is nothing to compare against
        if (isFirstRun()) {
            throw new FileAccessException("No master password has been set yet.");
        }

        // 1. Read the saved line "salt:hash"
        String line;
        try {
            line = Files.readString(USER_FILE, StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            throw new FileAccessException("Could not read the master password file.", e);
        }

        // 2. Split it into its two parts and turn the Base64 text back into bytes
        String[] parts = line.split(":");
        if (parts.length != 2) {
            throw new FileAccessException("The master password file is damaged.");
        }
        byte[] salt;
        byte[] savedHash;
        try {
            salt = Base64.getDecoder().decode(parts[0]);
            savedHash = Base64.getDecoder().decode(parts[1]);
        } catch (IllegalArgumentException e) {
            throw new FileAccessException("The master password file is damaged.", e);
        }

        // 3. Hash the typed password with the SAME salt
        byte[] typedHash = hashPassword(salt, password);

        // 4. Compare the two hashes. MessageDigest.isEqual always takes the same time,
        //    so an attacker cannot guess the hash by measuring how long the check takes.
        return MessageDigest.isEqual(savedHash, typedHash);
    }

    /**
     * Calculates SHA-256 of (salt + password).
     * @throws CryptoOperationException if SHA-256 is not available on this computer
     */
    private byte[] hashPassword(byte[] salt, String password) throws CryptoOperationException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);                                               // feed in the salt first
            return digest.digest(password.getBytes(StandardCharsets.UTF_8));   // then the password, and finish
        } catch (NoSuchAlgorithmException e) {
            throw new CryptoOperationException("SHA-256 hashing is not available.", e);
        }
    }
}