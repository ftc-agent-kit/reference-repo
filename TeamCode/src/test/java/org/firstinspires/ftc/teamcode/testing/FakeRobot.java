package org.firstinspires.ftc.teamcode.testing;

import com.pedropathing.algorithm.Algorithm;
import com.pedropathing.follower.Follower;
import com.pedropathing.localization.Localizer;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.lib.hardware.BulkRead;
import org.firstinspires.ftc.teamcode.robot.ExampleRobot;
import org.firstinspires.ftc.teamcode.robot.constants.LiftConstants;
import org.firstinspires.ftc.teamcode.robot.subsystems.Claw;
import org.firstinspires.ftc.teamcode.robot.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.robot.subsystems.Lift;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * Stand-in hardware for a whole robot. Each {@link #build()} makes a new {@link ExampleRobot}, as
 * each OpMode's init does, on the same recorders and the same hubs, so a test can run one OpMode
 * after another. A hub cannot be built off the robot, so plain objects stand in; {@code Handoff}
 * only checks whether two hubs are the same object.
 */
public final class FakeRobot {
    public final Recorder pinpoint = new Recorder();
    public final Recorder liftMotor = new Recorder();
    public final Recorder clawServo = new Recorder();
    /** Each {@code drive} call's forward, strafe and turn. */
    public final List<double[]> drives = new ArrayList<>();
    public final List<Pose> holds = new ArrayList<>();
    public int cacheClears;
    /** The lift's clock, in milliseconds. */
    public long nowMs;

    private final List<Object> hubs;
    // The lift's count on the hub, and the count in the bulk cache. As on the robot, a read with an
    // empty cache fills it, and the cache keeps that count until it is cleared.
    private int ticksOnHub;
    private Integer ticksCached;

    public FakeRobot() {
        this(Collections.singletonList(new Object()));
    }

    public FakeRobot(List<Object> hubs) {
        this.hubs = hubs;
        liftMotor.answer("getCurrentPosition", (Supplier<Integer>) () -> {
            if (ticksCached == null) ticksCached = ticksOnHub;
            return ticksCached;
        });
    }

    /** From now on the lift's encoder counts this height. A read sees it after the next cache clear. */
    public void liftReads(double inches) {
        ticksOnHub = (int) Math.round(inches * LiftConstants.TICKS_PER_INCH);
    }

    /** The power of every write to the lift motor, in order. */
    public List<Object> liftPowers() {
        return liftMotor.arguments("setPower");
    }

    /** True when no write gave the lift motor any power. */
    public boolean liftNeverPowered() {
        for (Object power : liftPowers()) if ((double) power != 0) return false;
        return true;
    }

    public ExampleRobot build() {
        Follower follower = new Follower(
                pinpoint.fake(Localizer.class),
                new Recorder().fake(com.pedropathing.drivetrain.Drivetrain.class),
                new Recorder().fake(Algorithm.class));
        Drivetrain drivetrain = new Drivetrain(follower) {
            @Override
            public void drive(double forward, double strafe, double turn) {
                drives.add(new double[] {forward, strafe, turn});
                super.drive(forward, strafe, turn);
            }

            @Override
            public void holdAt(Pose pose) {
                holds.add(pose);
                super.holdAt(pose);
            }
        };
        return new ExampleRobot(bulkRead(), drivetrain, lift(), new Claw(clawServo.fake(Servo.class)));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public BulkRead bulkRead() {
        return new BulkRead(Collections.emptyList()) {
            @Override
            public List<LynxModule> hubs() {
                return (List) hubs;
            }

            @Override
            public void clearCache() {
                cacheClears++;
                ticksCached = null;
            }
        };
    }

    public Lift lift() {
        return new Lift(liftMotor.fake(DcMotorEx.class), () -> nowMs);
    }
}
