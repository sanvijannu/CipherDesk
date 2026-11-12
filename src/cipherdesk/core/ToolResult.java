package cipherdesk.core;

public class ToolResult {
    private boolean success;
    private String message;

    public ToolResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}