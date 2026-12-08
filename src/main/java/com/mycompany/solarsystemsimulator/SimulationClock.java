package com.mycompany.solarsystemsimulator;

/** Converts JavaFX pulse times into a limited number of physics updates. */
final class SimulationClock {
    static final int DEFAULT_STEPS_PER_SECOND = 30;
    private static final int MAX_STEPS_PER_PULSE = 4;
    private static final long NANOS_PER_SECOND = 1_000_000_000;
    private long previousPulse = -1;
    private long updateCredit;

    /**
     * Counts the updates due since the last pulse and caps catch-up after a stall.
     *
     * @param now the current animation timestamp in nanoseconds
     * @param stepsPerSecond the requested real-time update rate
     * @return the number of physics updates to run on this pulse
     */
    int stepsDue(long now, int stepsPerSecond) {
        if (previousPulse >= 0) {
            long elapsed = Math.min(NANOS_PER_SECOND, now - previousPulse);
            updateCredit = Math.min(MAX_STEPS_PER_PULSE * NANOS_PER_SECOND,
                    updateCredit + elapsed * stepsPerSecond);
        }
        previousPulse = now;
        int due = (int) (updateCredit / NANOS_PER_SECOND);
        updateCredit %= NANOS_PER_SECOND;
        return due;
    }

    /** Discards elapsed real time when starting, resetting, or resuming a run. */
    void reset() {
        previousPulse = -1;
        updateCredit = 0;
    }
}
