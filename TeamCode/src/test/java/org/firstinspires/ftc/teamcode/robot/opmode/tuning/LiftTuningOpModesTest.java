package org.firstinspires.ftc.teamcode.robot.opmode.tuning;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.lib.hardware.BulkRead;
import org.firstinspires.ftc.teamcode.robot.constants.FieldConstants;
import org.firstinspires.ftc.teamcode.robot.constants.LiftConstants;
import org.firstinspires.ftc.teamcode.robot.logic.Handoff;
import org.firstinspires.ftc.teamcode.robot.subsystems.Lift;
import org.firstinspires.ftc.teamcode.testing.FakeRobot;
import org.firstinspires.ftc.teamcode.testing.OpModes;
import org.firstinspires.ftc.teamcode.testing.Recorder;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;

/** Runs Lift Encoder Check and Lift Tuner on stand-in hardware. */
public class LiftTuningOpModesTest {
    private final FakeRobot fake = new FakeRobot();
    private Recorder telemetry;

    @Before
    public void emptyTheBlackboard() {
        OpMode.blackboard.clear();
    }

    private LiftEncoderCheck encoderCheck() {
        LiftEncoderCheck check = new LiftEncoderCheck() {
            @Override
            protected BulkRead buildBulkRead() {
                return fake.bulkRead();
            }

            @Override
            protected Lift buildLift() {
                return fake.lift();
            }
        };
        telemetry = OpModes.prepare(check);
        return check;
    }

    private LiftTuner tuner() {
        LiftTuner tuner = new LiftTuner() {
            @Override
            protected BulkRead buildBulkRead() {
                return fake.bulkRead();
            }

            @Override
            protected Lift buildLift() {
                return fake.lift();
            }

            @Override
            protected Telemetry dashboardTelemetry() {
                return new Recorder().fake(Telemetry.class);
            }
        };
        telemetry = OpModes.prepare(tuner);
        return tuner;
    }

    /** A pose saved on the fake's hubs, as the last autonomous or teleop leaves it. */
    private void aPoseIsSaved() {
        fake.build().handoff(OpMode.blackboard).save(FieldConstants.blueScore());
    }

    private boolean nextTeleopKeeps() {
        Handoff teleop = fake.build().handoff(OpMode.blackboard);
        teleop.keepOrStartFresh(FieldConstants.blueStart());
        return teleop.kept();
    }

    @Test
    public void theEncoderCheckNeverPowersTheLiftInInitOrAfterPlay() {
        fake.liftReads(10);
        LiftEncoderCheck check = encoderCheck();
        check.init();
        for (int i = 0; i < 3; i++) check.init_loop();
        check.start();
        OpModes.press(check, pad -> {
            pad.dpad_up = true;
            pad.dpad_right = true;
            pad.x = true;
        });
        for (int i = 0; i < 3; i++) check.loop();

        assertTrue(fake.liftNeverPowered());
    }

    @Test
    public void theEncoderCheckShowsTheHeight() {
        LiftEncoderCheck check = encoderCheck();
        check.init();
        fake.liftReads(10);
        check.init_loop();

        assertEquals(10, (double) OpModes.data(telemetry, "height (in)"), 0.01);
    }

    @Test
    public void theEncoderCheckZeroesTheLiftAndTheNextTeleopStartsFresh() {
        aPoseIsSaved();
        encoderCheck().init();

        assertEquals(
                Arrays.asList(DcMotor.RunMode.STOP_AND_RESET_ENCODER, DcMotor.RunMode.RUN_WITHOUT_ENCODER),
                fake.liftMotor.arguments("setMode"));
        assertFalse(nextTeleopKeeps());
    }

    @Test
    public void theTunerZeroesTheLiftAndTheNextTeleopStartsFresh() {
        aPoseIsSaved();
        tuner().init();

        assertEquals(
                Arrays.asList(DcMotor.RunMode.STOP_AND_RESET_ENCODER, DcMotor.RunMode.RUN_WITHOUT_ENCODER),
                fake.liftMotor.arguments("setMode"));
        assertFalse(nextTeleopKeeps());
    }

    @Test
    public void theTunerPowersNoLiftDuringInit() {
        fake.liftReads(10);
        LiftTuner tuner = tuner();
        tuner.init();
        for (int i = 0; i < 5; i++) tuner.init_loop();

        assertTrue(fake.liftNeverPowered());
    }

    @Test
    public void theTunerShowsAStallCut() {
        LiftTuner tuner = tuner();
        tuner.init();
        tuner.start();
        OpModes.press(tuner, pad -> pad.dpad_up = true);
        for (; fake.nowMs <= LiftConstants.STALL_MS + 100; fake.nowMs += 20) tuner.loop();

        assertTrue(OpModes.lines(telemetry).contains(Lift.Cut.STALLED.message));
    }
}
