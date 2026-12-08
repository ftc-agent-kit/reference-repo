package org.firstinspires.ftc.teamcode.robot.logic;

/**
 * Notices a motor that pushes at its power cap without moving, such as a lift jammed on a stop or
 * a lift whose zero is wrong. Once that has lasted long enough it stays cut until {@link #clear()}.
 * The time comes in as an argument, so a unit test can step it.
 */
public final class StallCut {
    private boolean watching;
    private double fromHeight;
    private long sinceMs;
    private boolean cut;

    /** Forgets the stall. Call it when a new target is set. */
    public void clear() {
        watching = false;
        cut = false;
    }

    /**
     * Call once per loop with this loop's power and height. Returns true when the power must be cut.
     *
     * @param atCap true when the power asked for this loop is at the cap
     * @param still the height change, in inches, that still counts as not moving
     * @param stallMs how long the power may sit at the cap without moving
     */
    public boolean update(boolean atCap, double height, long nowMs, double still, double stallMs) {
        if (cut) return true;
        if (!atCap) {
            watching = false;
            return false;
        }
        if (!watching || Math.abs(height - fromHeight) > still) {
            watching = true;
            fromHeight = height;
            sinceMs = nowMs;
            return false;
        }
        cut = nowMs - sinceMs >= stallMs;
        return cut;
    }
}
