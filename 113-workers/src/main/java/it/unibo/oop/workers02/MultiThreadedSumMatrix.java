package it.unibo.oop.workers02;

import java.util.ArrayList;
import java.util.List;

/**
 * This class implements SumMatrix.
 *
 */
public final class MultiThreadedSumMatrix implements SumMatrix {
    private final int nThreads;

    /**
     * This constructor creates a MultiThreadedSumMatrix that use nThreads.
     * 
     * @param nThreads
     *            no. of thread performing the sum.
     */
    public MultiThreadedSumMatrix(final int nThreads) {
        this.nThreads = nThreads;
    }

    /**
     * This method sum all the elements in the matrix.
     * 
     * @see it.unibo.oop.workers02.SumMatrix#sum(double[][])
     */
    @Override
    public double sum(final double[][] matrix) {
        final int numRow = matrix.length % nThreads + matrix.length / nThreads;
        final List<Worker> workers = new ArrayList<>(nThreads);
        for (var i = 0; i < matrix.length; i += numRow) {
            workers.add(new Worker(matrix, new AxisSegment(i, numRow)));
        }
        return workers
            .stream()
            .peek(Worker::start)
            .peek(MultiThreadedSumMatrix::joinUninterruptibly)
            .mapToDouble(Worker::getRes)
            .sum();
    }

    @SuppressWarnings("PMD.AvoidPrintStackTrace")
    private static void joinUninterruptibly(final Worker target) {
        var joined = false;
        while (!joined) {
            try {
                target.join();
                joined = true;
            } catch (final InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private final class Worker implements Runnable {
        private final double[][] matrix;
        private final AxisSegment rowSegment;
        private final Thread thread;
        private long res;

        private Worker(final double[][] matrix, final AxisSegment rowSegment) {
            this.matrix = matrix;
            this.rowSegment = rowSegment;
            this.thread = new Thread(this);
        }

        void start() {
            thread.start();
        }

        void join() throws InterruptedException {
            thread.join();
        }

        @Override
        public synchronized void run() {
            IO.println("Working from row "
                + rowSegment.getPos()
                + " to row "
                + (rowSegment.getLength() - 1));

            for (int i = rowSegment.getPos(); i < matrix.length && i < rowSegment.getLength(); i++) {
                for (int j = 0; j < matrix[0].length; j++) {
                    res += matrix[i][j];
                }
            }
        }

        synchronized double getRes() {
            return res;
        }
    }

    private final class AxisSegment {
        private final int pos;
        private final int deltaPos;

        private AxisSegment(final int pos, final int deltaPos) {
            this.pos = pos;
            this.deltaPos = deltaPos;
        }

        private int getPos() {
            return pos;
        }

        private int getDeltaPos() {
            return deltaPos;
        }

        private int getLength() {
            return getPos() + getDeltaPos();
        }
    }
}
