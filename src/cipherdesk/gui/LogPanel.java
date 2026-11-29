package cipherdesk.gui;

import cipherdesk.exceptions.ToolException;
import cipherdesk.util.ActivityLogger;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.util.List;

/**
 * LogPanel shows the activity log (every action with its date and time).
 * It is a ToolPanel but has no tool of its own, so it passes null to the parent.
 */
public class LogPanel extends ToolPanel {

    private final ActivityLogger logger;

    public LogPanel(ActivityLogger logger) {
        super(null);
        this.logger = logger;

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refresh());

        JPanel inputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        inputs.add(new JLabel("Every action is recorded here with the date and time."));
        inputs.add(refreshButton);
        setInputPanel(inputs);

        refresh();
    }

    /** Reloads the log file and shows all lines. */
    public void refresh() {
        try {
            List<String> lines = logger.readAll();
            outputArea.setText(lines.isEmpty() ? "No activity yet." : String.join("\n", lines));
            outputArea.setCaretPosition(outputArea.getDocument().getLength());
        } catch (ToolException e) {
            showError(e);
        }
    }
}