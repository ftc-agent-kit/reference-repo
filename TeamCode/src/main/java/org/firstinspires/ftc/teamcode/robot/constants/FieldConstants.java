package org.firstinspires.ftc.teamcode.robot.constants;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.math.Pose;

/**
 * Poses for the blue alliance only, in Pedro Pathing's field frame: inches from the field corner
 * at the bottom left, heading in degrees counterclockwise from +x. {@code FieldFlip} makes the red
 * ones.
 */
@Config
public class FieldConstants {
    // Made-up poses for the example robot, not taken from any season's field. Work out your own.
    public static double START_X = 135, START_Y = 36, START_HEADING = 180;
    public static double SCORE_X = 108, SCORE_Y = 36, SCORE_HEADING = 180;
    public static double PARK_X = 124, PARK_Y = 60, PARK_HEADING = 90;

    public static Pose blueStart() {
        return new Pose(START_X, START_Y, Math.toRadians(START_HEADING));
    }

    public static Pose blueScore() {
        return new Pose(SCORE_X, SCORE_Y, Math.toRadians(SCORE_HEADING));
    }

    public static Pose bluePark() {
        return new Pose(PARK_X, PARK_Y, Math.toRadians(PARK_HEADING));
    }
}
