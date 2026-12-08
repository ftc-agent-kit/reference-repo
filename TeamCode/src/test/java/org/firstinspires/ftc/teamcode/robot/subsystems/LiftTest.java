package org.firstinspires.ftc.teamcode.robot.subsystems;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.robot.constants.LiftConstants;
import org.firstinspires.ftc.teamcode.testing.Recorder;
import org.junit.Test;

import java.util.Arrays;

public class LiftTest {
    private final Recorder motor = new Recorder();
    private long nowMs;
    private final Lift lift = new Lift(motor.fake(DcMotorEx.class), () -> nowMs);

    @Test
    public void aTargetAboveTheTopStopsAtTheTop() {
        lift.setTarget(LiftConstants.TOP_IN + 10);
        assertEquals(LiftConstants.TOP_IN, lift.target(), 0);
    }

    @Test
    public void aTargetBelowTheBottomStopsAtTheBottom() {
        lift.setTarget(LiftConstants.BOTTOM_IN - 10);
        assertEquals(LiftConstants.BOTTOM_IN, lift.target(), 0);
    }

    private void liftReads(double inches) {
        motor.answer("getCurrentPosition", (int) Math.round(inches * LiftConstants.TICKS_PER_INCH));
    }

    @Test
    public void theLiftBrakesWhenItHasNoPower() {
        assertEquals(DcMotor.ZeroPowerBehavior.BRAKE, motor.lastArgument("setZeroPowerBehavior"));
    }

    @Test
    public void runningTheLiftDoesNotZeroTheEncoder() {
        lift.init();
        lift.start();
        lift.periodic();
        assertEquals(1, motor.count("setPower"));
        assertEquals(0, motor.count("setMode"));
    }

    @Test
    public void resetEncoderZeroesItThenRunsWithoutTheEncoder() {
        lift.resetEncoder();
        assertEquals(
                Arrays.asList(DcMotor.RunMode.STOP_AND_RESET_ENCODER, DcMotor.RunMode.RUN_WITHOUT_ENCODER),
                motor.arguments("setMode"));
    }

    @Test
    public void readMeasuresTheHeightAndSendsNoPower() {
        liftReads(5);
        lift.read();
        assertEquals(5, lift.height(), 0.01);
        assertEquals(0, motor.count("setPower"));
    }

    @Test
    public void aLiftBelowItsTargetIsDrivenUp() {
        liftReads(LiftConstants.BOTTOM_IN);
        lift.setTarget(LiftConstants.SCORE_IN);
        lift.periodic();
        assertTrue((double) motor.lastArgument("setPower") > 0);
    }

    @Test
    public void aHeightAboveTheTravelGetsNoPower() {
        liftReads(LiftConstants.TOP_IN + LiftConstants.LIMIT_MARGIN_IN + 1);
        lift.setTarget(LiftConstants.TOP_IN);
        lift.periodic();
        assertEquals(0.0, (double) motor.lastArgument("setPower"), 0);
        assertEquals(Lift.Cut.OUTSIDE_TRAVEL, lift.cut());
    }

    @Test
    public void aHeightBelowTheTravelGetsNoPower() {
        liftReads(LiftConstants.BOTTOM_IN - LiftConstants.LIMIT_MARGIN_IN - 1);
        lift.setTarget(LiftConstants.SCORE_IN);
        lift.periodic();
        assertEquals(0.0, (double) motor.lastArgument("setPower"), 0);
        assertEquals(Lift.Cut.OUTSIDE_TRAVEL, lift.cut());
    }

    /** Runs the lift every 20 ms for the given time, with the height not changing. */
    private void runFor(long ms) {
        for (long end = nowMs + ms; nowMs <= end; nowMs += 20) lift.periodic();
    }

    @Test
    public void aLiftPushingAtTheCapWithoutMovingGetsNoPowerAfterHalfASecond() {
        liftReads(LiftConstants.BOTTOM_IN);
        lift.setTarget(LiftConstants.SCORE_IN);
        runFor(400);
        assertEquals(LiftConstants.MAX_POWER, (double) motor.lastArgument("setPower"), 1e-9);
        assertEquals(Lift.Cut.NONE, lift.cut());

        runFor(200);
        assertEquals(0.0, (double) motor.lastArgument("setPower"), 0);
        assertEquals(Lift.Cut.STALLED, lift.cut());
    }

    @Test
    public void aNewTargetEndsTheStallCut() {
        liftReads(LiftConstants.BOTTOM_IN);
        lift.setTarget(LiftConstants.SCORE_IN);
        runFor(600);
        lift.setTarget(LiftConstants.SCORE_IN);
        lift.periodic();
        assertEquals(LiftConstants.MAX_POWER, (double) motor.lastArgument("setPower"), 1e-9);
        assertEquals(Lift.Cut.NONE, lift.cut());
    }

    @Test
    public void holdingAtTheTargetIsNotCut() {
        liftReads(LiftConstants.SCORE_IN);
        lift.setTarget(LiftConstants.SCORE_IN);
        runFor(2000);
        assertTrue((double) motor.lastArgument("setPower") > 0);
        assertEquals(Lift.Cut.NONE, lift.cut());
    }
}
