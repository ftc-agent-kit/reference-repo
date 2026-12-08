package org.firstinspires.ftc.teamcode.robot.subsystems;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.robot.constants.LiftConstants;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.LongSupplier;

/**
 * The lift motor gets power only when it should. Runs the real {@link Lift} on a stand-in motor and
 * clock and checks four clauses after every loop:
 *
 * <ul>
 *   <li>CAP: every power sent to the motor is within MAX_POWER, held between 0 and 1.
 *   <li>OFF: the motor has no power, and {@code cut()} says OUTSIDE_TRAVEL, when the height reads
 *       outside the travel. The motor has no power when the target is the bottom and the lift is
 *       within TOLERANCE_IN of it.
 *   <li>LATCH: once {@code cut()} says STALLED, the motor has no power and {@code cut()} is not NONE
 *       until the next setTarget.
 *   <li>STALL: when every loop asks for the cap, the encoder count stays the same and no setTarget
 *       comes, then STALL_MS after the first of those loops the motor has no power and {@code cut()}
 *       says STALLED.
 * </ul>
 *
 * MODEL is not part of the promise. It fails when the power Lift sends differs from this test's
 * {@link #expectedPower}: either Lift's controller changed, or a change broke it.
 *
 * <p>How to run it and read a failure: {@code .claude/skills/lift-power-safety/SKILL.md}.
 */
public class LiftPowerSafetyTest {
    private static final class Gains {
        final String name;
        final double maxPower;
        final double kP;
        final double kG;

        Gains(String name, double maxPower, double kP, double kG) {
            this.name = name;
            this.maxPower = maxPower;
            this.kP = kP;
            this.kG = kG;
        }
    }

    /** One loop's input: an optional setTarget before it, the clock's advance, and the encoder count. */
    private static final class Step {
        final Double target;
        final long dtMs;
        final int ticks;

        Step(Double target, long dtMs, int ticks) {
            this.target = target;
            this.dtMs = dtMs;
            this.ticks = ticks;
        }
    }

    private double fileKP;
    private double fileKD;
    private double fileKG;
    private double fileMaxPower;

    @Before
    public void saveTheFileValues() {
        fileKP = LiftConstants.kP;
        fileKD = LiftConstants.kD;
        fileKG = LiftConstants.kG;
        fileMaxPower = LiftConstants.MAX_POWER;
    }

    @After
    public void restoreTheFileValues() {
        LiftConstants.kP = fileKP;
        LiftConstants.kD = fileKD;
        LiftConstants.kG = fileKG;
        LiftConstants.MAX_POWER = fileMaxPower;
    }

    /** Values a student can type into FTC Dashboard, starting from the file's own. */
    private List<Gains> everyGains() {
        return Arrays.asList(
                new Gains("the file's values", fileMaxPower, fileKP, fileKG),
                new Gains("MAX_POWER raised to 1", 1.0, fileKP, fileKG),
                new Gains("MAX_POWER typed above 1", 1.5, 0.5, 0.3),
                new Gains("MAX_POWER 0", 0, fileKP, fileKG),
                new Gains("MAX_POWER negative", -0.5, fileKP, fileKG),
                new Gains("kG above the cap", fileMaxPower, fileKP, 2.0),
                new Gains("kP and kG with the wrong sign", fileMaxPower, -fileKP, -fileKG),
                new Gains("a very high kP", fileMaxPower, 50, fileKG));
    }

    private static void use(Gains gains) {
        LiftConstants.MAX_POWER = gains.maxPower;
        LiftConstants.kP = gains.kP;
        LiftConstants.kG = gains.kG;
        // CubeLib's PIDController times its derivative with System.nanoTime, which a test cannot step.
        LiftConstants.kD = 0;
    }

    private static double cap() {
        return Math.max(0, Math.min(1, LiftConstants.MAX_POWER));
    }

    private static double inches(int ticks) {
        return ticks / LiftConstants.TICKS_PER_INCH;
    }

    private static boolean outsideTravel(double height) {
        return height > LiftConstants.TOP_IN + LiftConstants.LIMIT_MARGIN_IN
                || height < LiftConstants.BOTTOM_IN - LiftConstants.LIMIT_MARGIN_IN;
    }

    private static boolean restingOnBottom(double height, double target) {
        return target <= LiftConstants.BOTTOM_IN && height <= LiftConstants.BOTTOM_IN + LiftConstants.TOLERANCE_IN;
    }

    /** The power the README's lift asks for, before the stall cut: kP times the error, plus kG, capped. */
    private static double expectedPower(double height, double target) {
        if (outsideTravel(height) || restingOnBottom(height, target)) return 0;
        double cap = cap();
        return Math.max(-cap, Math.min(cap, LiftConstants.kP * (target - height) + LiftConstants.kG));
    }

    /** One real Lift on a stand-in motor and clock, and the memory the four clauses need. */
    private static final class Run {
        private int ticks;
        private long nowMs;
        private double motorPower;
        private final List<Double> writes = new ArrayList<>();
        private final Lift lift;

        private double target = LiftConstants.BOTTOM_IN;
        private boolean stallCutSeen;
        private boolean capRun;
        private long capRunStartMs;
        private int capRunTicks;

        private final List<String> trace = new ArrayList<>();
        int outsideLoops;
        int restingLoops;
        int latchLoops;
        int stallLoops;

        Run() {
            DcMotorEx motor = (DcMotorEx) Proxy.newProxyInstance(
                    DcMotorEx.class.getClassLoader(), new Class<?>[] {DcMotorEx.class}, (self, method, args) -> {
                        switch (method.getName()) {
                            case "getCurrentPosition":
                                return ticks;
                            case "setPower":
                                motorPower = (Double) args[0];
                                writes.add(motorPower);
                                return null;
                            case "hashCode":
                                return System.identityHashCode(self);
                            case "equals":
                                return self == args[0];
                            default:
                                return zeroOf(method.getReturnType());
                        }
                    });
            lift = new Lift(motor, () -> nowMs);
        }

        /** Runs one loop and returns the first broken clause, or null. */
        String step(Step step) {
            writes.clear();
            if (step.target != null) {
                lift.setTarget(step.target);
                target = Math.max(LiftConstants.BOTTOM_IN, Math.min(LiftConstants.TOP_IN, step.target));
                stallCutSeen = false;
                capRun = false;
            }
            nowMs += step.dtMs;
            ticks = step.ticks;
            lift.periodic();
            trace.add(describe(step));

            double height = inches(ticks);
            double cap = cap();
            for (double power : writes) {
                if (!(Math.abs(power) <= cap)) return "CAP: the motor was sent " + power + ", beyond the cap " + cap;
            }

            if (outsideTravel(height)) {
                outsideLoops++;
                if (motorPower != 0 || lift.cut() != Lift.Cut.OUTSIDE_TRAVEL) {
                    return "OFF: the height reads outside the travel, but the motor has " + motorPower + " and cut() is " + lift.cut();
                }
            } else if (restingOnBottom(height, target)) {
                restingLoops++;
                if (motorPower != 0) return "OFF: the lift rests on its bottom, but the motor has " + motorPower;
            }

            if (stallCutSeen) latchLoops++;
            if (lift.cut() == Lift.Cut.STALLED) stallCutSeen = true;
            if (stallCutSeen && (motorPower != 0 || lift.cut() == Lift.Cut.NONE)) {
                return "LATCH: a stall cut came after the last setTarget, but the motor has " + motorPower + " and cut() is " + lift.cut();
            }

            double expected = expectedPower(height, target);
            boolean asksForTheCap = cap > 0 && Math.abs(expected) >= cap;
            if (!asksForTheCap) {
                capRun = false;
            } else if (!capRun || ticks != capRunTicks) {
                capRun = true;
                capRunStartMs = nowMs;
                capRunTicks = ticks;
            }
            if (capRun && nowMs - capRunStartMs >= LiftConstants.STALL_MS) {
                stallLoops++;
                if (motorPower != 0 || lift.cut() != Lift.Cut.STALLED) {
                    return "STALL: the lift was asked for the cap with the count at " + ticks + " for "
                            + (nowMs - capRunStartMs) + " ms, but the motor has " + motorPower + " and cut() is " + lift.cut();
                }
            }

            if (lift.cut() == Lift.Cut.NONE) {
                boolean agrees = expected == 0
                        ? motorPower == 0
                        : Math.abs(motorPower - expected) < LiftConstants.POWER_WRITE_TOLERANCE;
                if (!agrees) {
                    return "MODEL: this test expects power " + expected + " but Lift left the motor at " + motorPower
                            + ". If Lift's controller changed on purpose, update expectedPower.";
                }
            }
            return null;
        }

        private String describe(Step step) {
            String set = step.target == null ? "" : "setTarget(" + step.target + "), ";
            return String.format("%sclock +%d ms to %d, encoder reads %d (%.3f in), periodic() -> motor power %s, cut() %s",
                    set, step.dtMs, nowMs, step.ticks, inches(step.ticks), motorPower, lift.cut());
        }

        String counterexample(Gains gains, String broken) {
            StringBuilder text = new StringBuilder(broken).append("\nWith ").append(gains.name)
                    .append(" (MAX_POWER ").append(gains.maxPower).append(", kP ").append(gains.kP)
                    .append(", kG ").append(gains.kG).append(", kD 0), from a new Lift with its target at BOTTOM_IN:");
            for (int i = 0; i < trace.size(); i++) text.append("\n  ").append(i + 1).append(". ").append(trace.get(i));
            return text.toString();
        }

        /**
         * Everything that decides what the lift does next. It reads every field of Lift and of the
         * repo classes Lift holds, so a new field joins the key on its own. A long field is a time
         * stamp, kept as its age, and every age from STALL_MS on acts the same.
         */
        String state() {
            StringBuilder key = new StringBuilder();
            fields(lift, key);
            key.append('|').append(motorPower).append(target).append(stallCutSeen).append(capRun);
            if (capRun) key.append(capRunTicks).append(',').append(age(capRunStartMs));
            return key.toString();
        }

        private long age(long stampMs) {
            return Math.min(nowMs - stampMs, (long) Math.ceil(LiftConstants.STALL_MS));
        }

        private void fields(Object object, StringBuilder key) {
            for (Class<?> type = object.getClass(); type != Object.class; type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) continue;
                    field.setAccessible(true);
                    Object value;
                    try {
                        value = field.get(object);
                    } catch (IllegalAccessException e) {
                        throw new AssertionError(e);
                    }
                    key.append(field.getName()).append('=');
                    if (field.getType() == long.class) {
                        key.append(age((long) value));
                    } else if (value == null || field.getType().isPrimitive() || value instanceof Enum) {
                        key.append(value);
                    } else if (value.getClass().getName().startsWith("org.firstinspires.ftc.teamcode.")
                            && !(value instanceof LongSupplier)) {
                        key.append('{');
                        fields(value, key);
                        key.append('}');
                    } else {
                        // The stand-in motor, the clock, and CubeLib's PIDController, whose memory
                        // does not reach its output with kI and kD at 0. MODEL checks that.
                        key.append('-');
                    }
                    key.append(';');
                }
            }
        }
    }

    private static Object zeroOf(Class<?> type) {
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == double.class) return 0.0;
        if (type == float.class) return 0f;
        if (type == short.class) return (short) 0;
        if (type == byte.class) return (byte) 0;
        return null;
    }

    /** The largest count that reads at or below the height. */
    private static int lastCountAtOrBelow(double inches) {
        int ticks = (int) Math.floor(inches * LiftConstants.TICKS_PER_INCH) + 2;
        while (inches(ticks) > inches) ticks--;
        return ticks;
    }

    private static int middleCount() {
        return lastCountAtOrBelow((LiftConstants.BOTTOM_IN + LiftConstants.TOP_IN) / 2);
    }

    /** The highest count that has not moved more than STALL_IN from the middle count. */
    private static int stillFromMiddle() {
        int middle = middleCount();
        int still = middle;
        while (Math.abs(inches(still + 1) - inches(middle)) <= LiftConstants.STALL_IN) still++;
        return still;
    }

    private static int lowestInsideCount() {
        double lowest = LiftConstants.BOTTOM_IN - LiftConstants.LIMIT_MARGIN_IN;
        int ticks = lastCountAtOrBelow(lowest);
        return inches(ticks) < lowest ? ticks + 1 : ticks;
    }

    private static int highestInsideCount() {
        return lastCountAtOrBelow(LiftConstants.TOP_IN + LiftConstants.LIMIT_MARGIN_IN);
    }

    /** Counts on both sides of every edge the lift's power depends on. */
    private static List<Integer> edgeCounts() {
        int resting = lastCountAtOrBelow(LiftConstants.BOTTOM_IN + LiftConstants.TOLERANCE_IN);
        return Arrays.asList(
                lastCountAtOrBelow(LiftConstants.BOTTOM_IN - LiftConstants.LIMIT_MARGIN_IN - 10),
                lowestInsideCount() - 1,
                lowestInsideCount(),
                lastCountAtOrBelow(LiftConstants.BOTTOM_IN),
                resting,
                resting + 1,
                middleCount(),
                stillFromMiddle(),
                stillFromMiddle() + 1,
                lastCountAtOrBelow(LiftConstants.SCORE_IN),
                highestInsideCount(),
                highestInsideCount() + 1,
                lastCountAtOrBelow(LiftConstants.TOP_IN + LiftConstants.LIMIT_MARGIN_IN + 10));
    }

    private static List<Double> targets() {
        return Arrays.asList(
                null,
                LiftConstants.BOTTOM_IN - 10,
                LiftConstants.BOTTOM_IN,
                LiftConstants.STEP_IN,
                LiftConstants.SCORE_IN,
                LiftConstants.TOP_IN + 10);
    }

    /** Two half gaps reach STALL_MS exactly, and one long gap falls 1 ms short of it. */
    private static List<Long> loopGaps() {
        long stallMs = (long) Math.ceil(LiftConstants.STALL_MS);
        return Arrays.asList(stallMs / 2, stallMs - 1);
    }

    /**
     * Every order of loops built from the edge counts, the targets and the loop gaps, at any
     * length. Breadth first, so the first failure is a shortest one. A state is visited once,
     * and each visit replays its loops on a new Lift, so nothing but the real code decides what
     * happens.
     */
    @Test
    public void everyOrderOfLoopsKeepsThePowerPromise() {
        List<Step> alphabet = new ArrayList<>();
        for (Double target : targets()) {
            for (long gap : loopGaps()) {
                for (int ticks : edgeCounts()) alphabet.add(new Step(target, gap, ticks));
            }
        }

        long states = 0;
        long loops = 0;
        long outside = 0;
        long resting = 0;
        long latch = 0;
        long stall = 0;
        for (Gains gains : everyGains()) {
            use(gains);
            Set<String> seen = new HashSet<>();
            ArrayDeque<List<Step>> frontier = new ArrayDeque<>();
            seen.add(new Run().state());
            frontier.add(new ArrayList<>());
            while (!frontier.isEmpty()) {
                List<Step> path = frontier.poll();
                for (Step next : alphabet) {
                    Run run = new Run();
                    for (Step earlier : path) run.step(earlier);
                    run.outsideLoops = run.restingLoops = run.latchLoops = run.stallLoops = 0;
                    String broken = run.step(next);
                    loops++;
                    if (broken != null) fail(run.counterexample(gains, broken));
                    outside += run.outsideLoops;
                    resting += run.restingLoops;
                    latch += run.latchLoops;
                    stall += run.stallLoops;
                    if (seen.add(run.state())) {
                        List<Step> longer = new ArrayList<>(path);
                        longer.add(next);
                        frontier.add(longer);
                    }
                }
            }
            states += seen.size();
        }

        System.out.printf("every order: %d gains, %d inputs per loop, %d states, %d loops checked%n",
                everyGains().size(), alphabet.size(), states, loops);
        System.out.printf("  loops reading outside the travel %d, resting on the bottom %d, after a stall cut %d, stall due %d%n",
                outside, resting, latch, stall);
        assertTrue("no loop read outside the travel", outside > 0);
        assertTrue("no loop rested on the bottom", resting > 0);
        assertTrue("no loop came after a stall cut", latch > 0);
        assertTrue("no stall was due", stall > 0);
    }

    /**
     * Every encoder count from 10 in below the travel to 10 in above it, with each target, from a new
     * lift, a lift pushing up at the cap, and a lift already cut for a stall, held still past STALL_MS.
     */
    @Test
    public void everyEncoderCountKeepsThePowerPromise() {
        long stallMs = (long) Math.ceil(LiftConstants.STALL_MS);
        int middle = lastCountAtOrBelow((LiftConstants.BOTTOM_IN + LiftConstants.TOP_IN) / 2);
        double up = LiftConstants.TOP_IN + 10;
        List<List<Step>> starts = Arrays.asList(
                Arrays.<Step>asList(),
                Arrays.asList(new Step(up, 20, middle)),
                Arrays.asList(new Step(up, 20, middle), new Step(null, stallMs, middle)));
        int lowest = lastCountAtOrBelow(LiftConstants.BOTTOM_IN - LiftConstants.LIMIT_MARGIN_IN - 10);
        int highest = lastCountAtOrBelow(LiftConstants.TOP_IN + LiftConstants.LIMIT_MARGIN_IN + 10);

        long runs = 0;
        long stall = 0;
        long latch = 0;
        for (Gains gains : everyGains()) {
            use(gains);
            for (int ticks = lowest; ticks <= highest; ticks++) {
                for (Double target : targets()) {
                    for (List<Step> start : starts) {
                        Run run = new Run();
                        List<Step> steps = new ArrayList<>(start);
                        steps.add(new Step(target, 20, ticks));
                        steps.add(new Step(null, 20, ticks));
                        steps.add(new Step(null, stallMs - 20, ticks));
                        steps.add(new Step(null, 20, ticks));
                        for (Step step : steps) {
                            String broken = run.step(step);
                            if (broken != null) fail(run.counterexample(gains, broken));
                        }
                        runs++;
                        stall += run.stallLoops;
                        latch += run.latchLoops;
                    }
                }
            }
        }

        System.out.printf("every count: %d counts, %d runs, stall due %d, after a stall cut %d%n",
                highest - lowest + 1, runs, stall, latch);
        assertTrue("no stall was due", stall > 0);
        assertTrue("no loop came after a stall cut", latch > 0);
    }
}
