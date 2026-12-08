package org.firstinspires.ftc.teamcode.robot.commands;

import org.firstinspires.ftc.teamcode.robot.constants.ClawConstants;
import org.firstinspires.ftc.teamcode.robot.constants.LiftConstants;
import org.firstinspires.ftc.teamcode.robot.subsystems.Claw;
import org.firstinspires.ftc.teamcode.robot.subsystems.Lift;

import io.github.kleongf.cubelib.fsm.State;
import io.github.kleongf.cubelib.fsm.StateMachine;
import io.github.kleongf.cubelib.fsm.Transition;
import io.github.kleongf.cubelib.robot.Command;

/**
 * Raise the lift, open the claw, close it, lower the lift. Build a new one for each use, so the
 * timeouts pick up any change made in FTC Dashboard.
 *
 * <p>A cancel leaves the lift's target where it was: a cancel during the raise leaves the lift
 * going up to the score height. Whoever cancels sends the lift down if it should go down.
 */
public class ScoreCommand extends Command {
    public ScoreCommand(Lift lift, Claw claw) {
        super(new StateMachine(
                new State("raise")
                        .onEnter(() -> lift.setTarget(LiftConstants.SCORE_IN))
                        .transition(new Transition(lift::atTarget))
                        .maxTime(LiftConstants.MOVE_TIMEOUT_MS)
                        // A lift that never arrives skips the release rather than dropping low.
                        .fallbackState("lower"),
                new State("release")
                        .onEnter(claw::open)
                        // A cancel runs only the current state's exit action, so the close lives here.
                        .onExit(claw::close)
                        .maxTime(ClawConstants.RELEASE_MS),
                new State("lower")
                        .onEnter(() -> lift.setTarget(LiftConstants.BOTTOM_IN))
                        .transition(new Transition(lift::atTarget))
                        .maxTime(LiftConstants.MOVE_TIMEOUT_MS)),
                lift, claw);
    }
}
