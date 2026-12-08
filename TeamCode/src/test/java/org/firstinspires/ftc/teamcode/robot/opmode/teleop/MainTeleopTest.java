package org.firstinspires.ftc.teamcode.robot.opmode.teleop;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.robot.ExampleRobot;
import org.firstinspires.ftc.teamcode.robot.constants.DrivetrainConstants;
import org.firstinspires.ftc.teamcode.robot.constants.FieldConstants;
import org.firstinspires.ftc.teamcode.robot.constants.LiftConstants;
import org.firstinspires.ftc.teamcode.robot.subsystems.Lift;
import org.firstinspires.ftc.teamcode.testing.FakeRobot;
import org.firstinspires.ftc.teamcode.testing.OpModes;
import org.firstinspires.ftc.teamcode.testing.Recorder;
import org.junit.Before;
import org.junit.Test;

/** Runs Blue TeleOp on stand-in hardware, the way the Driver Station runs it. */
public class MainTeleopTest {
    private final FakeRobot fake = new FakeRobot();
    private Recorder telemetry;

    @Before
    public void emptyTheBlackboard() {
        OpMode.blackboard.clear();
    }

    private MainTeleop teleop() {
        MainTeleop teleop = new BlueTeleop() {
            @Override
            protected ExampleRobot buildRobot() {
                return fake.build();
            }
        };
        telemetry = OpModes.prepare(teleop);
        return teleop;
    }

    private static void assertSamePlace(Pose expected, Object actual) {
        Pose pose = (Pose) actual;
        assertEquals(expected.x(), pose.x(), 1e-9);
        assertEquals(expected.y(), pose.y(), 1e-9);
        assertEquals(expected.heading(), pose.heading(), 1e-9);
    }

    @Test
    public void initAndInitLoopPowerNoLiftAndMoveNoClaw() {
        fake.liftReads(7);
        MainTeleop teleop = teleop();
        teleop.init();
        for (int i = 0; i < 5; i++) teleop.init_loop();

        assertTrue(fake.liftNeverPowered());
        assertEquals(0, fake.clawServo.count("setPosition"));
        assertNotNull(OpModes.lastLineStartingWith(telemetry, "On play the lift goes down"));
    }

    @Test
    public void backDuringInitStartsFreshOnTheStartPose() {
        fake.build().handoff(OpMode.blackboard).save(new Pose(100, 50, 0));
        MainTeleop teleop = teleop();
        teleop.init();
        teleop.init_loop();
        assertTrue(OpModes.lines(telemetry).get(0).startsWith("Kept"));
        assertEquals(0, fake.liftMotor.count("setMode"));

        OpModes.press(teleop, pad -> pad.back = true);
        teleop.init_loop();

        assertEquals(2, fake.liftMotor.count("setMode"));
        assertNotNull(OpModes.lastLineStartingWith(telemetry, "Started fresh"));
        assertSamePlace(FieldConstants.blueStart(), fake.pinpoint.lastArgument("setPose"));
    }

    @Test
    public void theLoopLeavesThePoseForTheNextOpMode() {
        Pose driven = new Pose(110, 40, 0);
        fake.pinpoint.answer("pose", driven);
        MainTeleop first = teleop();
        first.init();
        first.start();
        first.loop();

        MainTeleop next = teleop();
        next.init();
        next.init_loop();
        assertTrue(OpModes.lines(telemetry).get(0).startsWith("Kept"));
        assertSame(driven, fake.pinpoint.lastArgument("setPose"));
    }

    @Test
    public void theSticksAreScaledForTheFirstRun() {
        MainTeleop teleop = teleop();
        teleop.init();
        teleop.start();
        teleop.gamepad1.left_stick_y = -1;
        teleop.gamepad1.left_stick_x = -1;
        teleop.gamepad1.right_stick_x = -1;
        teleop.loop();

        assertArrayEquals(
                new double[] {DrivetrainConstants.DRIVE_SCALE, DrivetrainConstants.DRIVE_SCALE, DrivetrainConstants.TURN_SCALE},
                fake.drives.get(fake.drives.size() - 1), 1e-6);
    }

    @Test
    public void holdingBDrivesToTheScorePose() {
        MainTeleop teleop = teleop();
        teleop.init();
        teleop.start();
        teleop.gamepad1.b = true;
        teleop.loop();

        assertEquals(1, fake.holds.size());
        assertSamePlace(FieldConstants.blueScore(), fake.holds.get(0));
        assertTrue(fake.drives.isEmpty());
    }

    @Test
    public void theHeightShownInInitFollowsTheLift() {
        MainTeleop teleop = teleop();
        teleop.init();
        teleop.init_loop();
        fake.liftReads(7);
        teleop.init_loop();

        assertEquals(7, (double) OpModes.data(telemetry, "lift height (in)"), 0.01);
    }

    @Test
    public void aLiftReadingBelowItsStopIsShownAtInit() {
        MainTeleop teleop = teleop();
        teleop.init();
        fake.liftReads(LiftConstants.BOTTOM_IN - 2);
        teleop.init_loop();

        assertNotNull(OpModes.lastLineStartingWith(telemetry, "The lift reads below its bottom stop"));
    }

    @Test
    public void aLiftPowerCutIsShown() {
        MainTeleop teleop = teleop();
        teleop.init();
        teleop.start();
        fake.liftReads(LiftConstants.TOP_IN + LiftConstants.LIMIT_MARGIN_IN + 1);
        teleop.loop();

        assertTrue(OpModes.lines(telemetry).contains(Lift.Cut.OUTSIDE_TRAVEL.message));
    }
}
