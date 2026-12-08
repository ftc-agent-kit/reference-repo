package org.firstinspires.ftc.teamcode.robot.opmode.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.robot.ExampleRobot;
import org.firstinspires.ftc.teamcode.robot.commands.ScoreCommand;
import org.firstinspires.ftc.teamcode.robot.constants.DrivetrainConstants;
import org.firstinspires.ftc.teamcode.robot.constants.FieldConstants;
import org.firstinspires.ftc.teamcode.robot.constants.LiftConstants;
import org.firstinspires.ftc.teamcode.robot.logic.FieldFlip;
import org.firstinspires.ftc.teamcode.robot.logic.Handoff;
import org.firstinspires.ftc.teamcode.robot.subsystems.Lift;

import io.github.kleongf.cubelib.field.Alliance;

/**
 * Left stick drives, right stick turns, both scaled by DrivetrainConstants. X scores, Y cancels the
 * score, A cancels the score and sends the lift to the bottom.
 *
 * <p>Holding B makes the robot drive itself to the alliance's score pose. It uses Pedro Pathing's
 * example gains and the pose from the Pinpoint, so do not hold B until Pedro's tuners have run.
 * Pedro has no power limit for holding a pose, so B can drive at full power.
 *
 * <p>At init, {@link Handoff} keeps the last OpMode's pose and lift count when the hubs have not
 * been reset since, and otherwise starts fresh: it zeroes the lift and sets the start pose. The
 * Driver Station says which. Pressing BACK during Init starts fresh on purpose, after the robot was
 * moved by hand. A fresh start needs the lift on its bottom stop and the robot on the start pose.
 * Keep the robot still at init, because the Pinpoint recalibrates its IMU then.
 *
 * <p>On play the claw servo moves to its closed position, and a raised lift goes down to the bottom.
 */
public abstract class MainTeleop extends OpMode {
    private final Alliance alliance;
    private ExampleRobot robot;
    private Handoff handoff;
    private Pose start;
    private ScoreCommand scoreCommand;

    protected MainTeleop(Alliance alliance) {
        this.alliance = alliance;
    }

    /** The robot this OpMode drives. A unit test replaces it with stand-in hardware. */
    protected ExampleRobot buildRobot() {
        return new ExampleRobot(hardwareMap);
    }

    @Override
    public void init() {
        robot = buildRobot();
        robot.init();
        start = FieldFlip.forAlliance(FieldConstants.blueStart(), alliance);
        handoff = robot.handoff(blackboard);
        handoff.keepOrStartFresh(start);
    }

    @Override
    public void init_loop() {
        if (gamepad1.backWasPressed()) handoff.startFresh(start);
        robot.readLift();

        for (String line : handoff.initLines()) telemetry.addLine(line);
        telemetry.addData("pose", robot.drivetrain.pose());
        telemetry.addData("lift height (in)", robot.lift.height());
        if (robot.lift.height() < LiftConstants.BOTTOM_IN - LiftConstants.TOLERANCE_IN) {
            telemetry.addLine("The lift reads below its bottom stop, so its zero is wrong. Put it on its stop and press BACK.");
        }
        if (robot.lift.height() > LiftConstants.BOTTOM_IN + LiftConstants.TOLERANCE_IN) {
            telemetry.addLine("On play the lift goes down to the bottom.");
        }
        telemetry.update();
    }

    @Override
    public void start() {
        robot.start();
    }

    @Override
    public void loop() {
        if (gamepad1.xWasPressed()) {
            scoreCommand = new ScoreCommand(robot.lift, robot.claw);
            robot.schedule(scoreCommand);
        }
        if (gamepad1.yWasPressed() && scoreCommand != null) {
            robot.cancel(scoreCommand);
        }
        if (gamepad1.aWasPressed()) {
            if (scoreCommand != null) robot.cancel(scoreCommand);
            robot.lift.setTarget(LiftConstants.BOTTOM_IN);
        }

        if (gamepad1.b) {
            robot.drivetrain.holdAt(FieldFlip.forAlliance(FieldConstants.blueScore(), alliance));
        } else {
            robot.drivetrain.drive(
                    -gamepad1.left_stick_y * DrivetrainConstants.DRIVE_SCALE,
                    -gamepad1.left_stick_x * DrivetrainConstants.DRIVE_SCALE,
                    -gamepad1.right_stick_x * DrivetrainConstants.TURN_SCALE);
        }

        robot.periodic();
        handoff.save(robot.drivetrain.pose());

        telemetry.addData("pose", robot.drivetrain.pose());
        telemetry.addData("lift height (in)", robot.lift.height());
        telemetry.addData("claw open", robot.claw.isOpen());
        if (robot.lift.cut() != Lift.Cut.NONE) telemetry.addLine(robot.lift.cut().message);
        telemetry.update();
    }
}
