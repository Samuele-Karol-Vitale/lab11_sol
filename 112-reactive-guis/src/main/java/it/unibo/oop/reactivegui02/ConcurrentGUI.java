package it.unibo.oop.reactivegui02;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.slf4j.LoggerFactory;

import it.unibo.oop.JFrameUtil;

import org.slf4j.Logger;

import java.io.Serial;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Second example of reactive GUI.
 */
public final class ConcurrentGUI extends JFrame {
    private static final String UP_BUTTON_TEXT = "Up";
    private static final String DOWN_BUTTON_TEXT = "Down";
    private static final String STOP_BUTTON_TEXT = "Stop";
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(ConcurrentGUI.class);
    private final JLabel display = new JLabel();

    /**
     * Builds a new CGUI as in reactivegui02.png.
     */
    public ConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        final JPanel timerPanel = new JPanel();
        final JButton upButton = new JButton(UP_BUTTON_TEXT);
        final JButton downButton = new JButton(DOWN_BUTTON_TEXT);
        final JButton stopButton = new JButton(STOP_BUTTON_TEXT);
        final ExecutorService buttonExecutor = Executors.newSingleThreadExecutor();
        final Agent agent = new Agent();
        timerPanel.add(display);
        timerPanel.add(upButton);
        timerPanel.add(downButton);
        timerPanel.add(stopButton);
        setContentPane(timerPanel);
        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buttonExecutor.execute(agent);
        upButton.addActionListener(e -> agent.increment());
        downButton.addActionListener(e -> agent.decrement());
        stopButton.addActionListener(e -> {
            agent.stop();
            buttonExecutor.shutdown();
            upButton.setEnabled(false);
            downButton.setEnabled(false);
            stopButton.setEnabled(false);
        });
    }

    private final class Agent implements Runnable {
        private static final int INCREMENT_AMOUNT = 1;
        private static final int DECREMENT_AMOUNT = -1;
        private volatile boolean counterDirection = true;
        private volatile boolean stop; 
        private int counter;

        @Override
        public void run() {
            while (!stop) {
                try {
                    // The EDT doesn't access `counter` anymore, it doesn't need to be volatile
                    final var nextText = Integer.toString(this.counter);
                    SwingUtilities.invokeAndWait(() -> display.setText(nextText));
                    counter += counterDirection ? INCREMENT_AMOUNT : DECREMENT_AMOUNT;
                    Thread.sleep(100);
                } catch (InvocationTargetException | InterruptedException ex) {
                    LOGGER.error(ex.getMessage(), ex);
                }
            }
        }

        private void increment() {
            counterDirection = true;
        }

        private void decrement() {
            counterDirection = false;
        }

        private void stop() {
            stop = true;
        }
    }

}
