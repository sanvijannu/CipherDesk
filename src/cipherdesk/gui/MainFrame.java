package cipherdesk.gui;

import cipherdesk.tools.FileCryptoTool;
import cipherdesk.tools.HashTool;
import cipherdesk.tools.PasswordStrengthTool;
import cipherdesk.util.ActivityLogger;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * MainFrame is the main window of CipherDesk: one tab per tool plus the activity log.
 * Every tab is a ToolPanel (polymorphism).
 */
public class MainFrame extends JFrame {

    public MainFrame(ActivityLogger logger) {
        super("CipherDesk - A Java Security Toolkit");

        PasswordStrengthTool passwordTool = new PasswordStrengthTool();
        HashTool hashTool = new HashTool();
        FileCryptoTool cryptoTool = new FileCryptoTool();
        passwordTool.setLogger(logger);
        hashTool.setLogger(logger);
        cryptoTool.setLogger(logger);

        LogPanel logPanel = new LogPanel(logger);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Password Strength", new PasswordPanel(passwordTool));
        tabs.addTab("Hash Tool", new HashPanel(hashTool));
        tabs.addTab("File Encryptor", new CryptoPanel(cryptoTool));
        tabs.addTab("Activity Log", logPanel);
        // Reload the log every time the user opens the log tab
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == logPanel) {
                logPanel.refresh();
            }
        });

        add(tabs);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                logger.log("Application closed");
            }
        });
        setSize(820, 620);
        setLocationRelativeTo(null);
    }
}