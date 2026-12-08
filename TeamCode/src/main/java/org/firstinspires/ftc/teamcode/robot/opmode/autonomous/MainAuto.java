package org.firstinspires.ftc.teamcode.robot.opmode.autonomous;

import com.pedropathing.api.Paths;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.robot.ExampleRobot;
import org.firstinspires.ftc.teamcode.robot.commands.ScoreCommand;
import org.firstinspires.ftc.teamcode.robot.constants.FieldConstants;
import org.firstinspires.ftc.teamcode.robot.logic.FieldFlip;
import org.firstinspires.ftc.teamcode.robot.logic.Handoff;
import org.firstinspires.ftc.teamcode.robot.subsystems.Lift;

import io.github.kleongf.cubelib.field.Alliance;
import io.github.kleongf.cubelib.fsm.State;
import io.github.kleongf.cubelib.fsm.StateMachine;
import io.github.kleongf.cubelib.fsm.Transition;

/**
 * Drive to the score pose, run the same score command teleop uses, then park. Init with the lift on
 * its bottom stop and the robot still on the start pose: init always starts fresh, and the Driver
 * Station says so. It leaves the pose for teleop in the blackboard. Paths run at the first-run speed
 * limit in {@code pedro/Constants}.
 */
public abstract class MainAuto extends OpMode {
    private final Alliance alliance;
    private ExampleRobot robot;
    private Handoff handoff;
    private StateMachine routine;

    protected MainAuto(Alliance alliance) {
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

        Pose start = FieldFlip.forAlliance(FieldConstants.blueStart(), alliance);
        Pose score = FieldFlip.forAlliance(FieldConstants.blueScore(), alliance);
        Pose park = FieldFlip.forAlliance(FieldConstants.bluePark(), alliance);
        handoff = robot.handoff(blackboard);
        handoff.startFresh(start);

        ScoreCommand scoreCommand = new ScoreCommand(robot.lift, robot.claw);
        routine = new StateMachine(
                new State("drive to score")
                        .onEnter(() -> robot.drivetrain.followPath(Paths.line(start, score).linear(start, score)))
                        .transition(new Transition(() -> !robot.drivetrain.isBusy())),
                new State("score")
                        .onEnter(() -> robot.schedule(scoreCommand))
                        .transition(new Transition(scoreCommand::isFinished)),
                new State("park")
                        .onEnter(() -> robot.drivetrain.followPath(Paths.line(score, park).linear(score, park)))
                        .transition(new Transition(() -> !robot.drivetrain.isBusy())));
    }

    @Override
    public void init_loop() {
        robot.readLift();
        for (String line : handoff.initLines()) telemetry.addLine(line);
        telemetry.addData("pose", robot.drivetrain.pose());
        telemetry.addData("lift height (in)", robot.lift.height());
        telemetry.update();
    }

    @Override
    public void start() {
        robot.start();
        routine.start();
    }

    @Override
    public void loop() {
        routine.periodic();
        robot.periodic();
        handoff.save(robot.drivetrain.pose());

        telemetry.addData("pose", robot.drivetrain.pose());
        telemetry.addData("lift height (in)", robot.lift.height());
        telemetry.addData("routine done", routine.isFinished());
        if (robot.lift.cut() != Lift.Cut.NONE) telemetry.addLine(robot.lift.cut().message);
        telemetry.update();
    }
}
