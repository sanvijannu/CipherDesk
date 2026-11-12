package cipherdesk.core;

public class ToolInput {
    private String text;
    private String filePath;
    private String password;
    private String option;
    private String expected;

    public ToolInput(String text, String filePath, String password) {
        this(text, filePath, password, "", "");
    }

    public ToolInput(String text, String filePath, String password,
                     String option, String expected) {
        this.text = text;
        this.filePath = filePath;
        this.password = password;
        this.option = option;
        this.expected = expected;
    }

    public String getText() { return text; }
    public String getFilePath() { return filePath; }
    public String getPassword() { return password; }
    public String getOption() { return option; }
    public String getExpected() { return expected; }
}