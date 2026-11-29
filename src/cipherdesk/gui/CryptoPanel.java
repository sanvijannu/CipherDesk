package cipherdesk.gui;

import cipherdesk.core.SecurityTool;
import cipherdesk.core.ToolInput;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * CryptoPanel is the tab for the file encryptor / decryptor.
 * The user picks a file, types a password and chooses Encrypt or Decrypt.
 */
public class CryptoPanel extends ToolPanel {

    private final JTextField fileField = new JTextField(30);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JRadioButton encryptMode = new JRadioButton("Encrypt", true);
    private final JRadioButton decryptMode = new JRadioButton("Decrypt");

    public CryptoPanel(SecurityTool tool) {
        super(tool);

        ButtonGroup group = new ButtonGroup();
        group.add(encryptMode);
        group.add(decryptMode);

        fileField.setEditable(false);
        JButton browse = new JButton("Browse...");
        browse.addActionListener(e -> chooseFileInto(fileField));

        JButton run = new JButton("Run");
        run.addActionListener(e -> process());

        JPanel inputs = new JPanel(new GridLayout(0, 1, 0, 4));
        inputs.add(row(new JLabel("Action:"), encryptMode, decryptMode));
        inputs.add(row(new JLabel("File:"), fileField, browse));
        inputs.add(row(new JLabel("Password:"), passwordField));
        inputs.add(row(run));
        setInputPanel(inputs);
    }

    private void process() {
        String filePath = emptyToNull(fileField.getText());
        if (filePath == null) {
            showErrorMessage("Please choose a file first.");
            return;
        }
        String password = new String(passwordField.getPassword());
        String option = encryptMode.isSelected() ? "ENCRYPT" : "DECRYPT";
        runTool(new ToolInput(null, filePath, password, option, null));
    }

    private static JPanel row(Component... parts) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        for (Component part : parts) {
            row.add(part);
        }
        return row;
    }
}