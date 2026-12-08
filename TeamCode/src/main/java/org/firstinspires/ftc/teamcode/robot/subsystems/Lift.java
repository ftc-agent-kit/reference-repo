package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.lib.hardware.CachedMotor;
import org.firstinspires.ftc.teamcode.robot.constants.LiftConstants;
import org.firstinspires.ftc.teamcode.robot.logic.LiftMath;
import org.firstinspires.ftc.teamcode.robot.logic.StallCut;

import java.util.function.LongSupplier;

import io.github.kleongf.cubelib.controllers.PIDController;
import io.github.kleongf.cubelib.robot.Subsystem;

public class Lift implements Subsystem {
    /** Why the lift got no power in the last update, with a line for the Driver Station. */
    public enum Cut {
        NONE(""),
        OUTSIDE_TRAVEL("Lift power cut: the height reads outside the travel, so the zero is wrong. Press Stop."),
        STALLED("Lift power cut: it pushed at MAX_POWER without moving. Press Stop and look, or set a new target to try again.");

        public final String message;

        Cut(String message) {
            this.message = message;
        }
    }

    private final CachedMotor motor;
    private final LongSupplier clockMs;
    private final PIDController pid = new PIDController(LiftConstants.kP, 0, LiftConstants.kD);
    private final StallCut stallCut = new StallCut();

    private double target = LiftConstants.BOTTOM_IN;
    private double height;
    private Cut cut = Cut.NONE;

    public Lift(HardwareMap hardwareMap) {
        this(hardwareMap.get(DcMotorEx.class, LiftConstants.MOTOR_NAME));
    }

    public Lift(DcMotorEx liftMotor) {
        this(liftMotor, () -> System.nanoTime() / 1_000_000);
    }

    /** {@code clockMs} gives the time in milliseconds. A test passes its own clock. */
    public Lift(DcMotorEx liftMotor, LongSupplier clockMs) {
        liftMotor.setDirection(LiftConstants.DIRECTION);
        liftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motor = new CachedMotor(liftMotor, LiftConstants.POWER_WRITE_TOLERANCE);
        this.clockMs = clockMs;
    }

    /**
     * Stops the motor and makes the current height zero. Call it only with the lift resting on its
     * bottom stop. The hub keeps the count between OpModes, so {@code Handoff} decides when to call it.
     */
    public void resetEncoder() {
        motor.resetEncoder();
    }

    /** Reads the height and sends no power, so it is safe during init. */
    public void read() {
        height = LiftMath.ticksToInches(motor.getCurrentPosition(), LiftConstants.TICKS_PER_INCH);
    }

    /** Also ends a stall cut, so the lift tries again. */
    public void setTarget(double inches) {
        target = LiftMath.clampTarget(inches, LiftConstants.BOTTOM_IN, LiftConstants.TOP_IN);
        stallCut.clear();
    }

    public double target() {
        return target;
    }

    /** The height read in the last update. */
    public double height() {
        return height;
    }

    public boolean atTarget() {
        return LiftMath.atTarget(height, target, LiftConstants.TOLERANCE_IN);
    }

    /** Why the last update gave the motor no power, or {@link Cut#NONE}. */
    public Cut cut() {
        return cut;
    }

    @Override
    public void periodic() {
        read();

        // Gains are read every loop so a change in FTC Dashboard takes effect without a restart.
        pid.setP(LiftConstants.kP);
        pid.setD(LiftConstants.kD);
        double feedback = pid.calculate(height, target);

        boolean outside = LiftMath.outsideTravel(height, LiftConstants.BOTTOM_IN, LiftConstants.TOP_IN, LiftConstants.LIMIT_MARGIN_IN);
        boolean off = outside || LiftMath.restingOnBottom(height, target, LiftConstants.BOTTOM_IN, LiftConstants.TOLERANCE_IN);
        double power = LiftMath.power(feedback, LiftConstants.kG, LiftConstants.MAX_POWER, off);
        boolean stalled = stallCut.update(LiftMath.atCap(power, LiftConstants.MAX_POWER), height,
                clockMs.getAsLong(), LiftConstants.STALL_IN, LiftConstants.STALL_MS);

        cut = outside ? Cut.OUTSIDE_TRAVEL : stalled ? Cut.STALLED : Cut.NONE;
        motor.setPower(stalled ? 0 : power);
    }
}
