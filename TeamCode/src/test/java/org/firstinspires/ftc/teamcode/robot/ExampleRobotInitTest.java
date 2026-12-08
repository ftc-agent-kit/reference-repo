package org.firstinspires.ftc.teamcode.robot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.robot.logic.Handoff;
import org.firstinspires.ftc.teamcode.testing.FakeRobot;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** What the robot does during an OpMode's init, with stand-in hardware. */
public class ExampleRobotInitTest {
    private final Pose start = new Pose(135, 36, Math.toRadians(180));

    @Test
    public void aFreshStartZeroesThisRobotsLiftAndSetsThisRobotsPose() {
        FakeRobot fake = new FakeRobot(Collections.emptyList());
        ExampleRobot robot = fake.build();
        robot.init();
        robot.handoff(new HashMap<>()).startFresh(start);

        assertEquals(
                Arrays.asList(DcMotor.RunMode.STOP_AND_RESET_ENCODER, DcMotor.RunMode.RUN_WITHOUT_ENCODER),
                fake.liftMotor.arguments("setMode"));
        assertSame(start, fake.pinpoint.lastArgument("setPose"));
    }

    @Test
    public void teleopAfterAutonomousOnTheSameHubsKeepsTheLiftCount() {
        Map<String, Object> blackboard = new HashMap<>();
        List<Object> hubs = Arrays.asList(new Object(), new Object());
        FakeRobot fake = new FakeRobot(hubs);
        fake.build().handoff(blackboard).startFresh(start);
        int modeChangesInAutonomous = fake.liftMotor.count("setMode");

        Handoff teleop = fake.build().handoff(blackboard);
        teleop.keepOrStartFresh(start);
        assertTrue(teleop.kept());
        assertEquals(modeChangesInAutonomous, fake.liftMotor.count("setMode"));
    }

    @Test
    public void readingTheLiftAtInitMovesNothing() {
        FakeRobot fake = new FakeRobot(Collections.emptyList());
        ExampleRobot robot = fake.build();
        fake.liftReads(7);
        robot.init();
        robot.readLift();

        assertEquals(7, robot.lift.height(), 0.01);
        assertEquals(1, fake.cacheClears);
        assertEquals(0, fake.liftMotor.count("setPower"));
        assertEquals(0, fake.clawServo.count("setPosition"));
    }
}
