package org.firstinspires.ftc.teamcode.robot.opmode.autonomous;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.robot.ExampleRobot;
import org.firstinspires.ftc.teamcode.robot.constants.FieldConstants;
import org.firstinspires.ftc.teamcode.robot.constants.LiftConstants;
import org.firstinspires.ftc.teamcode.robot.logic.Handoff;
import org.firstinspires.ftc.teamcode.robot.subsystems.Lift;
import org.firstinspires.ftc.teamcode.testing.FakeRobot;
import org.firstinspires.ftc.teamcode.testing.OpModes;
import org.firstinspires.ftc.teamcode.testing.Recorder;
import org.junit.Before;
import org.junit.Test;

/** Runs Blue Auto on stand-in hardware, the way the Driver Station runs it. */
public class MainAutoTest {
    private final FakeRobot fake = new FakeRobot();
    private Recorder telemetry;

    @Before
    public void emptyTheBlackboard() {
        OpMode.blackboard.clear();
    }

    private MainAuto auto() {
        MainAuto auto = new BlueAuto() {
            @Override
            protected ExampleRobot buildRobot() {
                return fake.build();
            }
        };
        telemetry = OpModes.prepare(auto);
        return auto;
    }

    @Test
    public void initStartsFreshEvenWithAPoseSavedOnTheseHubs() {
        fake.build().handoff(OpMode.blackboard).save(new Pose(100, 50, 0));
        auto().init();

        assertEquals(2, fake.liftMotor.count("setMode"));
        Pose set = (Pose) fake.pinpoint.lastArgument("setPose");
        assertEquals(FieldConstants.blueStart().x(), set.x(), 1e-9);
        assertEquals(FieldConstants.blueStart().y(), set.y(), 1e-9);
    }

    @Test
    public void initLoopSaysItStartedFreshAndMovesNothing() {
        MainAuto auto = auto();
        auto.init();
        fake.liftReads(3);
        for (int i = 0; i < 5; i++) auto.init_loop();

        assertTrue(OpModes.lines(telemetry).get(0).startsWith("Started fresh"));
        assertEquals(3, (double) OpModes.data(telemetry, "lift height (in)"), 0.01);
        assertNotNull(OpModes.lastLineStartingWith(telemetry, "That is right only if the lift sits on its bottom stop"));
        assertTrue(fake.liftNeverPowered());
        assertEquals(0, fake.clawServo.count("setPosition"));
    }

    @Test
    public void theLoopLeavesThePoseForTeleop() {
        Pose driven = new Pose(110, 40, 0);
        fake.pinpoint.answer("pose", driven);
        MainAuto auto = auto();
        auto.init();
        auto.start();
        auto.loop();

        Handoff teleop = fake.build().handoff(OpMode.blackboard);
        teleop.keepOrStartFresh(FieldConstants.blueStart());
        assertTrue(teleop.kept());
        assertSame(driven, fake.pinpoint.lastArgument("setPose"));
    }

    @Test
    public void aLiftPowerCutIsShown() {
        MainAuto auto = auto();
        auto.init();
        auto.start();
        fake.liftReads(LiftConstants.TOP_IN + LiftConstants.LIMIT_MARGIN_IN + 1);
        auto.loop();

        assertTrue(OpModes.lines(telemetry).contains(Lift.Cut.OUTSIDE_TRAVEL.message));
    }
}
