package cipherdesk.gui;

import cipherdesk.exceptions.ToolException;
import cipherdesk.util.ActivityLogger;
import cipherdesk.util.AuthService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;

/**
 * LoginDialog is the first window the user sees.
 * On the very first run it asks the user to create a master password;
 * after that it asks for the master password to unlock the app.
 */
public class LoginDialog extends JDialog {

    private final AuthService auth;
    private final ActivityLogger logger;
    private final boolean firstRun;

    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField confirmField = new JPasswordField(20);
    private boolean authenticated = false;

    public LoginDialog(AuthService auth, ActivityLogger logger) {
        super((Frame) null, "CipherDesk - Login", true);
        this.auth = auth;
        this.logger = logger;
        this.firstRun = auth.isFirstRun();

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        if (firstRun) {
            form.add(new JLabel("Welcome! Create a master password (at least 6 characters):"));
            form.add(passwordField);
            form.add(new JLabel("Confirm master password:"));
            form.add(confirmField);
        } else {
            form.add(new JLabel("Enter your master password to unlock CipherDesk:"));
            form.add(passwordField);
        }

        JButton submit = new JButton(firstRun ? "Create Password" : "Login");
        submit.addActionListener(e -> submit());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(submit);

        add(form, java.awt.BorderLayout.CENTER);
        add(buttons, java.awt.BorderLayout.SOUTH);
        getRootPane().setDefaultButton(submit); // pressing Enter clicks the button

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    /** @return true only if the user created or entered the correct master password */
    public boolean isAuthenticated() {
        return authenticated;
    }

    private void submit() {
        String password = new String(passwordField.getPassword());
        try {
            if (firstRun) {
                String confirm = new String(confirmField.getPassword());
                if (!password.equals(confirm)) {
                    showError("The two passwords do not match.");
                    return;
                }
                auth.register(password);
                logger.log("Master password created");
                authenticated = true;
                dispose();
            } else if (auth.login(password)) {
                logger.log("Login successful");
                authenticated = true;
                dispose();
            } else {
                logger.log("Login failed: wrong master password");
                showError("Wrong password. Please try again.");
                passwordField.setText("");
            }
        } catch (ToolException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}