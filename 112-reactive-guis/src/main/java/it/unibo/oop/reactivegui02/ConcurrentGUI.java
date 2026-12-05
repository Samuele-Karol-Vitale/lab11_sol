package it.unibo.oop.reactivegui02;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import java.io.Serial;

/**
 * Second example of reactive GUI.
 */
public final class ConcurrentGUI extends JFrame {
    private static final String UP_BUTTON_TEXT = "Up";
    private static final String DOWN_BUTTON_TEXT = "Down";
    private static final String STOP_BUTTON_TEXT = "Stop";
    @Serial
    private static final long serialVersionUID = 1L;
    private static final JLabel display = new JLabel();
    private ConcurrentGUI() {
        final JPanel timerPanel = new JPanel();
        final JButton upButton = new JButton(UP_BUTTON_TEXT);
        final JButton downButton = new JButton(DOWN_BUTTON_TEXT);
        final JButton stopButton = new JButton(STOP_BUTTON_TEXT);
        timerPanel.add(display);
        timerPanel.add(upButton);
        timerPanel.add(downButton);
        timerPanel.add(stopButton);
        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

}
