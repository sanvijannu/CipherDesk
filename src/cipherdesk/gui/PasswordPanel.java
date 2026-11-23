package cipherdesk.gui;

import cipherdesk.core.SecurityTool;
import cipherdesk.core.ToolInput;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import java.awt.FlowLayout;

/**
 * PasswordPanel is the tab for the password strength checker.
 * The user types a password and clicks Check; the tool rates how strong it is.
 */
public class PasswordPanel extends ToolPanel {

    private final JPasswordField passwordField = new JPasswordField(25);

    public PasswordPanel(SecurityTool tool) {
        super(tool);

        JButton checkButton = new JButton("Check");
        checkButton.addActionListener(e -> checkPassword());
        passwordField.addActionListener(e -> checkPassword()); // pressing Enter also checks

        JPanel inputs = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputs.add(new JLabel("Password:"));
        inputs.add(passwordField);
        inputs.add(checkButton);
        setInputPanel(inputs);
    }

    /** Sends the typed password to the tool. Only the password field is used. */
    private void checkPassword() {
        String password = new String(passwordField.getPassword());
        runTool(new ToolInput(null, null, password));
    }
}