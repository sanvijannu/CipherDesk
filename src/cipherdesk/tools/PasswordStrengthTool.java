package cipherdesk.tools;

import cipherdesk.core.BaseTool;
import cipherdesk.core.ToolInput;
import cipherdesk.core.ToolResult;
import cipherdesk.exceptions.InvalidInputException;
import cipherdesk.exceptions.ToolException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PasswordStrengthTool extends BaseTool {

    private static final List<String> COMMON = Arrays.asList(
            "password", "123456", "12345678", "qwerty", "abc123", "letmein", "admin", "iloveyou");

    public PasswordStrengthTool() {
        super("Password Strength Checker",
              "Rates a password as Weak, Medium or Strong and explains why.");
    }

    @Override
    protected void validate(ToolInput input) throws ToolException {
        String pw = input.getPassword();
        if (pw == null || pw.isEmpty()) {
            throw new InvalidInputException("Password cannot be empty.");
        }
    }

    @Override
    protected ToolResult execute(ToolInput input) {
        String pw = input.getPassword();
        int score = 0;
        List<String> tips = new ArrayList<>();

        if (pw.length() >= 8) score++; else tips.add("Use at least 8 characters.");
        if (pw.length() >= 12) score++;
        if (pw.matches(".*[a-z].*")) score++; else tips.add("Add lowercase letters.");
        if (pw.matches(".*[A-Z].*")) score++; else tips.add("Add uppercase letters.");
        if (pw.matches(".*\\d.*")) score++; else tips.add("Add digits.");
        if (pw.matches(".*[^A-Za-z0-9].*")) score++; else tips.add("Add special characters.");

        String level;
        if (COMMON.contains(pw.toLowerCase())) {
            level = "Weak";
            tips.add("This is a very common password.");
        } else if (score <= 2) {
            level = "Weak";
        } else if (score <= 4) {
            level = "Medium";
        } else {
            level = "Strong";
        }

        String message = "Strength: " + level + " (score " + score + "/6)";
        if (!tips.isEmpty()) {
            message += "\nTips: " + String.join(" ", tips);
        }
        return new ToolResult(true, message);
    }
}