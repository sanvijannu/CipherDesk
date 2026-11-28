package cipherdesk.gui;

import cipherdesk.core.SecurityTool;
import cipherdesk.core.ToolInput;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * HashPanel is the tab for the hash tool.
 * The user hashes either some text or a file with SHA-256, SHA-1 or MD5.
 * If an expected hash is typed in, the tool checks whether it matches (verify);
 * if it is left empty, the tool just generates the hash.
 */
public class HashPanel extends ToolPanel {

    private final JRadioButton textMode = new JRadioButton("Text", true);
    private final JRadioButton fileMode = new JRadioButton("File");
    private final JTextField textField = new JTextField(30);
    private final JTextField fileField = new JTextField(25);
    private final JButton browseButton = new JButton("Browse...");
    private final JComboBox<String> algorithmBox =
            new JComboBox<>(new String[] {"SHA-256", "SHA-1", "MD5"});
    private final JTextField expectedField = new JTextField(30);

    public HashPanel(SecurityTool tool) {
        super(tool);

        // Only one of "Text" or "File" can be selected at a time.
        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(textMode);
        modeGroup.add(fileMode);
        textMode.addActionListener(e -> updateMode());
        fileMode.addActionListener(e -> updateMode());

        fileField.setEditable(false); // the path is filled in by the Browse button
        browseButton.addActionListener(e -> chooseFileInto(fileField));

        JButton runButton = new JButton("Generate / Verify");
        runButton.addActionListener(e -> generateOrVerify());

        // One row per line of the form.
        JPanel inputs = new JPanel(new GridLayout(0, 1, 0, 4));
        inputs.add(row(new JLabel("Hash a:"), textMode, fileMode));
        inputs.add(row(new JLabel("Text:"), textField));
        inputs.add(row(new JLabel("File:"), fileField, browseButton));
        inputs.add(row(new JLabel("Algorithm:"), algorithmBox));
        inputs.add(row(new JLabel("Expected hash (optional):"), expectedField));
        inputs.add(row(runButton));
        setInputPanel(inputs);

        updateMode();
    }

    /** Turns on the text box or the file picker, depending on which mode is selected. */
    private void updateMode() {
        boolean useText = textMode.isSelected();
        textField.setEnabled(useText);
        fileField.setEnabled(!useText);
        browseButton.setEnabled(!useText);
    }

    /** Collects the form values and runs the tool. */
    private void generateOrVerify() {
        String algorithm = (String) algorithmBox.getSelectedItem();
        String expected = emptyToNull(expectedField.getText()); // null means "just generate"

        String text = null;
        String filePath = null;
        if (textMode.isSelected()) {
            text = textField.getText(); // not trimmed: spaces change the hash
        } else {
            filePath = emptyToNull(fileField.getText());
            if (filePath == null) {
                showErrorMessage("Please choose a file first.");
                return;
            }
        }

        runTool(new ToolInput(text, filePath, null, algorithm, expected));
    }

    /** Small helper: puts components side by side in one left-aligned row. */
    private static JPanel row(Component... parts) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        for (Component part : parts) {
            row.add(part);
        }
        return row;
    }
}