package cipherdesk.gui;

import cipherdesk.core.SecurityTool;
import cipherdesk.core.ToolInput;
import cipherdesk.core.ToolResult;
import cipherdesk.exceptions.ToolException;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Font;

/**
 * ToolPanel is the parent class of every tab in CipherDesk (inheritance).
 * It holds one SecurityTool and gives every tab the same things:
 * an output box, a way to show results, a way to show errors,
 * and a file-chooser helper. Each subclass only adds its own inputs and buttons.
 */
public abstract class ToolPanel extends JPanel {

    /** The tool this tab uses. Stored as the interface type, so any tool fits here (polymorphism). */
    protected final SecurityTool tool;

    /** Read-only box at the bottom of the tab where results are shown. */
    protected final JTextArea outputArea;

    /**
     * @param tool the tool this panel works with (null for tabs that are not tools, like the log viewer)
     */
    protected ToolPanel(SecurityTool tool) {
        this.tool = tool;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        outputArea = new JTextArea(8, 40);
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        add(new JScrollPane(outputArea), BorderLayout.CENTER);
    }

    /**
     * Places the subclass's input fields at the top of the tab,
     * under a one-line description of the tool.
     */
    protected final void setInputPanel(JComponent inputs) {
        JPanel top = new JPanel(new BorderLayout(5, 5));
        if (tool != null) {
            top.add(new JLabel(tool.getDescription()), BorderLayout.NORTH);
        }
        top.add(inputs, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
    }

    /**
     * Runs the tool with the given input and shows the result.
     * tool.run() is called through the SecurityTool interface, so this one
     * method works for every tool (polymorphism). Errors never crash the app.
     */
    protected final void runTool(ToolInput input) {
        try {
            ToolResult result = tool.run(input);
            showResult(result);
        } catch (ToolException e) {
            showError(e);
        } catch (RuntimeException e) {
            // Safety net: an unexpected bug inside a tool must not close the app.
            showErrorMessage("Unexpected error: " + e.getMessage());
        }
    }

    /** Writes a tool's result into the output box. */
    protected void showResult(ToolResult result) {
        String status = result.isSuccess() ? "SUCCESS" : "FAILED";
        outputArea.setText("[" + status + "]\n" + result.getMessage());
    }

    /** Shows a ToolException's message in a pop-up error box. */
    protected void showError(ToolException e) {
        showErrorMessage(e.getMessage());
    }

    /** Shows any error message in a pop-up error box. */
    protected final void showErrorMessage(String message) {
        if (message == null || message.isEmpty()) {
            message = "Something went wrong.";
        }
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Opens a "choose file" window and puts the chosen file's path into the given text field. */
    protected final void chooseFileInto(JTextField target) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            target.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    /** Returns null when the text is empty or only spaces, otherwise the trimmed text. */
    protected static String emptyToNull(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return text.trim();
    }
}