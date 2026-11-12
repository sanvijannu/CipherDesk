package cipherdesk.tools;

import cipherdesk.core.BaseTool;
import cipherdesk.core.ToolInput;
import cipherdesk.core.ToolResult;
import cipherdesk.exceptions.CryptoOperationException;
import cipherdesk.exceptions.FileAccessException;
import cipherdesk.exceptions.InvalidInputException;
import cipherdesk.exceptions.ToolException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.List;

public class HashTool extends BaseTool {

    private static final List<String> SUPPORTED = Arrays.asList("SHA-256", "SHA-1", "MD5");

    public HashTool() {
        super("Hash Tool",
              "Generates a SHA-256, SHA-1 or MD5 hash of text or a file and can verify it.");
    }

    private boolean has(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private String algorithm(ToolInput input) {
        return has(input.getOption()) ? input.getOption().trim().toUpperCase() : "SHA-256";
    }

    @Override
    protected void validate(ToolInput input) throws ToolException {
        if (!has(input.getText()) && !has(input.getFilePath())) {
            throw new InvalidInputException("Enter some text or choose a file.");
        }
        if (!SUPPORTED.contains(algorithm(input))) {
            throw new InvalidInputException("Unsupported algorithm. Use SHA-256, SHA-1 or MD5.");
        }
        if (has(input.getFilePath()) && !Files.isRegularFile(Paths.get(input.getFilePath()))) {
            throw new FileAccessException("File not found: " + input.getFilePath());
        }
    }

    @Override
    protected ToolResult execute(ToolInput input) throws ToolException {
        String algo = algorithm(input);
        try {
            MessageDigest md = MessageDigest.getInstance(algo);

            if (has(input.getFilePath())) {
                Path path = Paths.get(input.getFilePath());
                try (InputStream in = Files.newInputStream(path)) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        md.update(buffer, 0, read);
                    }
                }
            } else {
                md.update(input.getText().getBytes(StandardCharsets.UTF_8));
            }

            String hash = toHex(md.digest());
            String message = algo + ": " + hash;

            if (has(input.getExpected())) {
                boolean match = hash.equalsIgnoreCase(input.getExpected().trim());
                message += match ? "\nVerification: MATCH" : "\nVerification: DOES NOT MATCH";
            }
            return new ToolResult(true, message);

        } catch (NoSuchAlgorithmException e) {
            throw new CryptoOperationException("Algorithm not available: " + algo, e);
        } catch (IOException e) {
            throw new FileAccessException("Could not read the file.", e);
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}