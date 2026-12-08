package org.firstinspires.ftc.teamcode.robot.logic;

import io.github.kleongf.cubelib.math.MathUtil;

/** The lift's arithmetic, with no hardware in it, so it runs in a unit test. */
public final class LiftMath {
    private LiftMath() {}

    public static double ticksToInches(int ticks, double ticksPerInch) {
        return ticks / ticksPerInch;
    }

    public static double clampTarget(double inches, double bottom, double top) {
        return MathUtil.clamp(inches, bottom, top);
    }

    public static boolean atTarget(double height, double target, double tolerance) {
        return Math.abs(target - height) <= tolerance;
    }

    /** True when the lift is asked to sit at the bottom and is already there. */
    public static boolean restingOnBottom(double height, double target, double bottom, double tolerance) {
        return target <= bottom && height <= bottom + tolerance;
    }

    /**
     * True when the height reads more than the margin above the top or below the bottom. The lift
     * cannot be there, so the count or the zero is wrong and the motor must not chase it.
     */
    public static boolean outsideTravel(double height, double bottom, double top, double margin) {
        return height > top + margin || height < bottom - margin;
    }

    /**
     * Feedback plus gravity compensation, capped at the maximum power. The cap itself is kept
     * between 0 and 1. {@code off} gives no power: use it for a lift resting on its bottom stop, so
     * the motor does not push against the frame, and for a height outside the travel.
     */
    public static double power(double feedback, double kG, double maxPower, boolean off) {
        if (off) return 0;
        double cap = cap(maxPower);
        return MathUtil.clamp(feedback + kG, -cap, cap);
    }

    /** True when the power is as large as the cap lets it be, up or down. */
    public static boolean atCap(double power, double maxPower) {
        double cap = cap(maxPower);
        return cap > 0 && Math.abs(power) >= cap;
    }

    private static double cap(double maxPower) {
        return MathUtil.clamp(maxPower, 0, 1);
    }
}
