package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import io.github.kleongf.cubelib.robot.Subsystem;

/**
 * Owns the drive motors and the Pinpoint through Pedro Pathing's follower. Every method sets what
 * the follower should do; only {@link #periodic()} reads the Pinpoint and writes the motors.
 */
public class Drivetrain implements Subsystem {
    private final Follower follower;

    public Drivetrain(HardwareMap hardwareMap) {
        this(Constants.create(hardwareMap));
    }

    public Drivetrain(Follower follower) {
        this.follower = follower;
    }

    /** Robot-centric powers. Positive strafe is left and positive turn is counterclockwise. */
    public void drive(double forward, double strafe, double turn) {
        follower.manual(forward, strafe, turn);
    }

    public void holdAt(Pose pose) {
        follower.hold(pose);
    }

    public void followPath(Path path) {
        follower.follow(path);
    }

    /**
     * True while following a path and until the robot settles at its end. {@link #holdAt} on its
     * own does not make this true.
     */
    public boolean isBusy() {
        return follower.isBusy();
    }

    public Pose pose() {
        return follower.pose();
    }

    public void setPose(Pose pose) {
        follower.setPose(pose);
    }

    @Override
    public void periodic() {
        follower.update();
    }
}
