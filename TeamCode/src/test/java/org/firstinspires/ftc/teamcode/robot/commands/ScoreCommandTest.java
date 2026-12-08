package org.firstinspires.ftc.teamcode.robot.commands;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.robot.constants.ClawConstants;
import org.firstinspires.ftc.teamcode.robot.constants.LiftConstants;
import org.firstinspires.ftc.teamcode.robot.subsystems.Claw;
import org.firstinspires.ftc.teamcode.robot.subsystems.Lift;
import org.firstinspires.ftc.teamcode.testing.Recorder;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.kleongf.cubelib.fsm.State;
import io.github.kleongf.cubelib.fsm.StateMachine;
import io.github.kleongf.cubelib.robot.Command;
import io.github.kleongf.cubelib.robot.CommandScheduler;
import io.github.kleongf.cubelib.robot.Subsystem;

public class ScoreCommandTest {
    private final double releaseMs = ClawConstants.RELEASE_MS;
    private final double moveTimeoutMs = LiftConstants.MOVE_TIMEOUT_MS;

    private final Recorder liftMotor = new Recorder();
    private Lift lift;
    private Claw claw;
    private final CommandScheduler scheduler = new CommandScheduler();

    @Before
    public void buildRobot() {
        lift = new Lift(liftMotor.fake(DcMotorEx.class));
        claw = new Claw(new Recorder().fake(Servo.class));
        scheduler.register(lift, claw);
    }

    @After
    public void restoreConstants() {
        ClawConstants.RELEASE_MS = releaseMs;
        LiftConstants.MOVE_TIMEOUT_MS = moveTimeoutMs;
    }

    private void liftReads(double inches) {
        liftMotor.answer("getCurrentPosition", (int) Math.round(inches * LiftConstants.TICKS_PER_INCH));
    }

    @Test
    public void raisesThenReleasesThenLowers() {
        ClawConstants.RELEASE_MS = 0;
        ScoreCommand score = new ScoreCommand(lift, claw);
        scheduler.schedule(score);
        assertEquals(LiftConstants.SCORE_IN, lift.target(), 0);

        liftReads(LiftConstants.SCORE_IN);
        scheduler.run();
        assertTrue(claw.isOpen());

        scheduler.run();
        assertFalse(claw.isOpen());
        assertEquals(LiftConstants.BOTTOM_IN, lift.target(), 0);

        liftReads(LiftConstants.BOTTOM_IN);
        scheduler.run();
        assertFalse(scheduler.isScheduled(score));
    }

    @Test
    public void cancellingDuringTheReleaseClosesTheClaw() {
        ScoreCommand score = new ScoreCommand(lift, claw);
        scheduler.schedule(score);
        liftReads(LiftConstants.SCORE_IN);
        scheduler.run();
        assertTrue(claw.isOpen());

        scheduler.cancel(score);
        assertFalse(claw.isOpen());
    }

    @Test
    public void aSecondScoreCancelsTheFirst() {
        ScoreCommand first = new ScoreCommand(lift, claw);
        scheduler.schedule(first);
        liftReads(LiftConstants.SCORE_IN);
        scheduler.run();
        assertTrue(claw.isOpen());

        ScoreCommand second = new ScoreCommand(lift, claw);
        scheduler.schedule(second);
        assertFalse(scheduler.isScheduled(first));
        assertTrue(scheduler.isScheduled(second));
        assertFalse(claw.isOpen());
    }

    /** A command that runs until cancelled and needs only the given subsystem. */
    private static Command needing(Subsystem subsystem) {
        return new Command(new StateMachine(new State("run until cancelled")), subsystem);
    }

    @Test
    public void aCommandThatNeedsOnlyTheLiftCancelsTheScore() {
        ScoreCommand score = new ScoreCommand(lift, claw);
        scheduler.schedule(score);
        scheduler.schedule(needing(lift));
        assertFalse(scheduler.isScheduled(score));
    }

    @Test
    public void aCommandThatNeedsOnlyTheClawCancelsTheScore() {
        ScoreCommand score = new ScoreCommand(lift, claw);
        scheduler.schedule(score);
        scheduler.schedule(needing(claw));
        assertFalse(scheduler.isScheduled(score));
    }

    @Test
    public void aLiftThatNeverArrivesSkipsTheRelease() {
        LiftConstants.MOVE_TIMEOUT_MS = 0;
        ScoreCommand score = new ScoreCommand(lift, claw);
        scheduler.schedule(score);

        scheduler.run();
        assertFalse(claw.isOpen());
        assertEquals(LiftConstants.BOTTOM_IN, lift.target(), 0);
    }
}
