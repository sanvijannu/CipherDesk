package cipherdesk;

import cipherdesk.core.SecurityTool;
import cipherdesk.core.ToolInput;
import cipherdesk.tools.HashTool;
import cipherdesk.tools.PasswordStrengthTool;

public class Main {
    public static void main(String[] args) throws Exception {
        SecurityTool pw = new PasswordStrengthTool();
        System.out.println(pw.run(new ToolInput(null, null, "abc")).getMessage());
        System.out.println(pw.run(new ToolInput(null, null, "Syntax#2026ok")).getMessage());

        SecurityTool hash = new HashTool();
        System.out.println(hash.run(new ToolInput("hello", null, null)).getMessage());
    }
}