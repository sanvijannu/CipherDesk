package cipherdesk;

import cipherdesk.gui.LoginDialog;
import cipherdesk.gui.MainFrame;
import cipherdesk.util.ActivityLogger;
import cipherdesk.util.AuthService;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Starts CipherDesk: first the login window, then the main window. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // If the system look fails, Swing's default look is used instead.
            }

            AuthService auth = new AuthService();
            ActivityLogger logger = new ActivityLogger("activity.log");

            LoginDialog login = new LoginDialog(auth, logger);
            login.setVisible(true); // waits here until the dialog closes

            if (login.isAuthenticated()) {
                new MainFrame(logger).setVisible(true);
            } else {
                System.exit(0); // login window was closed without logging in
            }
        });
    }
}