package com.mycompany.solarsystemsimulator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SimulationClockTest {
    /** Checks that the same playback rate gives the same number of updates at two refresh rates. */
    @Test
    public void countsUpdatesIndependentlyOfDisplayRefreshRate() {
        assertEquals(30, countUpdatesOverOneSecond(30, 60));
        assertEquals(30, countUpdatesOverOneSecond(30, 120));
        assertEquals(15, countUpdatesOverOneSecond(15, 60));
        assertEquals(120, countUpdatesOverOneSecond(120, 60));
    }

    /** Verifies that a delayed pulse cannot cause a long catch-up and reset discards pending time. */
    @Test
    public void limitsCatchUpAndForgetsTimeAfterReset() {
        SimulationClock clock = new SimulationClock();
        assertEquals(0, clock.stepsDue(0L, 30));
        assertEquals(4, clock.stepsDue(9_000_000_000L, 30));
        assertEquals(0, clock.stepsDue(9_001_000_000L, 30));
        clock.reset();
        assertEquals(0, clock.stepsDue(10_000_000_000L, 30));
    }

    /**
     * Counts updates requested during one simulated second of animation callbacks.
     *
     * @param rate the requested physics updates per second
     * @param pulses the simulated display pulses per second
     * @return the number of physics updates requested
     */
    private int countUpdatesOverOneSecond(int rate, int pulses) {
        SimulationClock clock = new SimulationClock();
        int count = 0;
        for (int pulse = 0; pulse <= pulses; pulse++) {
            count += clock.stepsDue(pulse * 1_000_000_000L / pulses, rate);
        }
        return count;
    }
}
