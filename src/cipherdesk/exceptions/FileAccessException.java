package cipherdesk.exceptions;

public class FileAccessException extends ToolException {
    public FileAccessException(String message) { super(message); }
    public FileAccessException(String message, Throwable cause) { super(message, cause); }
}