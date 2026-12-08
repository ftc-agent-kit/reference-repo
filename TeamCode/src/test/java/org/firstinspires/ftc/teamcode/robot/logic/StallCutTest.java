package org.firstinspires.ftc.teamcode.robot.logic;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class StallCutTest {
    private static final double STILL_IN = 0.25;
    private static final double STALL_MS = 500;

    private final StallCut stallCut = new StallCut();

    private boolean update(boolean atCap, double height, long nowMs) {
        return stallCut.update(atCap, height, nowMs, STILL_IN, STALL_MS);
    }

    @Test
    public void pushingAtTheCapWithoutMovingCutsAfterHalfASecond() {
        assertFalse(update(true, 5, 0));
        assertFalse(update(true, 5.1, 499));
        assertTrue(update(true, 5.1, 500));
    }

    @Test
    public void theCutLastsUntilCleared() {
        update(true, 5, 0);
        update(true, 5, 500);
        assertTrue(update(false, 5, 600));
        assertTrue(update(true, 9, 700));

        stallCut.clear();
        assertFalse(update(true, 5, 800));
    }

    @Test
    public void aNormalRaiseFromRestIsNotCut() {
        // At a cap of 0.3 the lift speeds up to about 7.5 in/s. Take a slow start: no movement
        // for the first 100 ms, then 2 in/s for 200 ms, then 7.5 in/s, all at the cap.
        double height = 0;
        for (long t = 0; t <= 3000; t += 20) {
            if (t > 300) height += 7.5 * 0.020;
            else if (t > 100) height += 2 * 0.020;
            assertFalse("cut at " + t + " ms", update(true, height, t));
        }
    }

    @Test
    public void holdingAtTheTargetIsNotCut() {
        for (long t = 0; t <= 5000; t += 20) {
            assertFalse(update(false, 20, t));
        }
    }

    @Test
    public void leavingTheCapStartsTheWaitAgain() {
        update(true, 5, 0);
        update(true, 5, 400);
        update(false, 5, 450);
        assertFalse(update(true, 5, 500));
        assertFalse(update(true, 5, 990));
        assertTrue(update(true, 5, 1000));
    }
}
