package it.unibo.oop.reactivegui03;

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
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Third experiment with reactive gui.
 */
public final class AnotherConcurrentGUI extends JFrame {
    private static final int THREAD_NUM_REACTIVE_UI = 2;
    private static final String UP_BUTTON_TEXT = "Up";
    private static final String DOWN_BUTTON_TEXT = "Down";
    private static final String STOP_BUTTON_TEXT = "Stop";
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(AnotherConcurrentGUI.class);
    private final JLabel display = new JLabel();

    /**
     * Builds a new CGUI as in reactivegui02.png.
     */
    public AnotherConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        final JPanel timerPanel = new JPanel();
        final JButton upButton = new JButton(UP_BUTTON_TEXT);
        final JButton downButton = new JButton(DOWN_BUTTON_TEXT);
        final JButton stopButton = new JButton(STOP_BUTTON_TEXT);
        final ExecutorService buttonExecutor = Executors.newFixedThreadPool(THREAD_NUM_REACTIVE_UI);
        final CounterAgent cAgent = new CounterAgent();
            final Runnable stopProcedure = () -> {
            cAgent.stop();
            buttonExecutor.shutdown();
            upButton.setEnabled(false);
            downButton.setEnabled(false);
            stopButton.setEnabled(false);
        };
        final TimerAgent tAgent = new TimerAgent(stopProcedure);

        timerPanel.add(display);
        timerPanel.add(upButton);
        timerPanel.add(downButton);
        timerPanel.add(stopButton);
        setContentPane(timerPanel);
        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buttonExecutor.execute(cAgent);
        buttonExecutor.execute(tAgent);
        upButton.addActionListener(e -> cAgent.increment());
        downButton.addActionListener(e -> cAgent.decrement());
        stopButton.addActionListener(e -> stopProcedure.run());
    }

    private final class CounterAgent implements Runnable {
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

    private final class TimerAgent implements Runnable {
        private static final long DELAY = 10_000;
        private final Runnable stopAction;

        private TimerAgent(final Runnable stopAction) {
            Objects.requireNonNull(stopAction, "I USE A Runnable");
            this.stopAction = stopAction;
        }

        @Override
        public void run() {
            try {
                Thread.sleep(DELAY);
            } catch (final InterruptedException ex) {
                LOGGER.error(ex.getMessage(), ex);
            }
            SwingUtilities.invokeLater(stopAction::run);
        }
    }
}
