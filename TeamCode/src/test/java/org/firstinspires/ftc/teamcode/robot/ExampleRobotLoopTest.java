package org.firstinspires.ftc.teamcode.robot;

import static org.junit.Assert.assertEquals;

import com.pedropathing.algorithm.Algorithm;
import com.pedropathing.follower.Follower;
import com.pedropathing.localization.Localizer;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.lib.hardware.BulkRead;
import org.firstinspires.ftc.teamcode.robot.subsystems.Claw;
import org.firstinspires.ftc.teamcode.robot.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.robot.subsystems.Lift;
import org.firstinspires.ftc.teamcode.testing.Recorder;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Runs the robot's loop with stand-in hardware and counts what reaches each device. */
public class ExampleRobotLoopTest {
    private static final int LOOPS = 50;

    private final List<String> events = new ArrayList<>();
    private final Recorder pinpoint = new Recorder();
    private final Recorder liftMotor = new Recorder();
    private final Recorder clawServo = new Recorder();

    @Before
    public void runTheLoop() {
        BulkRead bulkRead = new BulkRead(Collections.emptyList()) {
            @Override
            public void clearCache() {
                events.add("clear cache");
            }
        };
        Follower follower = new Follower(
                pinpoint.fake(Localizer.class),
                new Recorder().fake(com.pedropathing.drivetrain.Drivetrain.class),
                new Recorder().fake(Algorithm.class));
        Drivetrain drivetrain = new Drivetrain(follower) {
            @Override
            public void periodic() {
                events.add("drivetrain");
                super.periodic();
            }
        };
        Lift lift = new Lift(liftMotor.fake(DcMotorEx.class)) {
            @Override
            public void periodic() {
                events.add("lift");
                super.periodic();
            }
        };
        Claw claw = new Claw(clawServo.fake(Servo.class)) {
            @Override
            public void periodic() {
                events.add("claw");
                super.periodic();
            }
        };

        ExampleRobot robot = new ExampleRobot(bulkRead, drivetrain, lift, claw);
        robot.init();
        robot.start();
        for (int i = 0; i < LOOPS; i++) robot.periodic();
    }

    @Test
    public void eachLoopClearsTheCacheOnceThenUpdatesEachSubsystemOnce() {
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < LOOPS; i++) {
            expected.addAll(Arrays.asList("clear cache", "drivetrain", "lift", "claw"));
        }
        assertEquals(expected, events);
    }

    @Test
    public void thePinpointIsReadOncePerLoop() {
        assertEquals(LOOPS, pinpoint.count("update"));
    }

    @Test
    public void theLiftEncoderIsReadOncePerLoop() {
        assertEquals(LOOPS, liftMotor.count("getCurrentPosition"));
    }

    @Test
    public void aLiftAtRestIsSentOnePowerInFiftyLoops() {
        assertEquals(1, liftMotor.count("setPower"));
    }

    @Test
    public void aClosedClawIsSentOnePositionInFiftyLoops() {
        assertEquals(1, clawServo.count("setPosition"));
    }
}
