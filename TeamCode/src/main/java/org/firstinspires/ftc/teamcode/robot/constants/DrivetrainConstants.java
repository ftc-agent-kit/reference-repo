package org.firstinspires.ftc.teamcode.robot.constants;

import com.acmerobotics.dashboard.config.Config;

/**
 * Pedro Pathing's tuned follower values live in {@code pedro/Constants}, where Pedro's tuners
 * write them. {@code pedro/Constants} copies the names here once, when that class first loads, so
 * a change to a name in FTC Dashboard does nothing. Change a name here and rebuild.
 */
@Config
public class DrivetrainConstants {
    public static String FRONT_LEFT_MOTOR = "FRONT_LEFT_MOTOR";
    public static String FRONT_RIGHT_MOTOR = "FRONT_RIGHT_MOTOR";
    public static String BACK_LEFT_MOTOR = "BACK_LEFT_MOTOR";
    public static String BACK_RIGHT_MOTOR = "BACK_RIGHT_MOTOR";
    public static String PINPOINT = "PINPOINT";

    // First-run limits on the teleop sticks: full stick gives this fraction of full power.
    // Raise DRIVE_SCALE in steps toward 1.0 once the team has driven the robot at the current one.
    public static double DRIVE_SCALE = 0.5;
    public static double TURN_SCALE = 0.6;
}
