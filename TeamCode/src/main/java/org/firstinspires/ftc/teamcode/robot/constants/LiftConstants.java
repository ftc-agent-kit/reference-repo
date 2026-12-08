package org.firstinspires.ftc.teamcode.robot.constants;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@Config
public class LiftConstants {
    public static String MOTOR_NAME = "LIFT_MOTOR";
    public static DcMotorSimple.Direction DIRECTION = DcMotorSimple.Direction.FORWARD;

    // Encoder counts per output turn over the spool's circumference. ROBOT.md names the motor
    // (5203, 13.7:1), the spool (38 mm diameter) and the rigging (continuous, so the claw rises as
    // far as the string winds onto the spool). goBILDA's page for that motor gives 384.5 counts per
    // output turn. 384.5 / (pi * 38 mm / 25.4 mm per inch) = 384.5 / 4.70 in = 81.8.
    // A cascade-rigged slide moves its last stage faster than the string, so it needs a new number.
    public static double TICKS_PER_INCH = 81.8;

    // Made-up starting gains for the example robot, never tuned. Find your own with LiftTuner.
    public static double kP = 0.15;
    public static double kD = 0.005;
    public static double kG = 0.08;
    // Low until LiftTuner shows that the encoder and the motor agree. Raise it in steps, in this
    // file, as the README's first run says.
    public static double MAX_POWER = 0.3;
    public static double POWER_WRITE_TOLERANCE = 0.005;

    // Made-up heights for the example robot's 24 in of travel. Measure your own lift's travel.
    public static double BOTTOM_IN = 0;
    public static double TOP_IN = 24;
    public static double SCORE_IN = 20;
    // LiftTuner's small step, for the first powered check.
    public static double STEP_IN = 2;
    public static double TOLERANCE_IN = 0.5;
    // A height this far above TOP_IN or below BOTTOM_IN cannot be real, so the motor gets no power.
    public static double LIMIT_MARGIN_IN = 1;
    // When the power sits at MAX_POWER and the height moves less than STALL_IN for STALL_MS, the
    // lift gets no power until a new target is set. At 0.3 the lift moves about 3.7 in in 0.5 s,
    // so a lift that moves at all never trips it.
    public static double STALL_IN = 0.25;
    public static double STALL_MS = 500;
    // Sized for MAX_POWER 0.3. At 0.3 the spool turns at most 0.3 * 435 RPM, about 10 in/s with no
    // load and about 7.5 in/s lifting, so 20 in takes about 2.7 s plus a slow last inch. After
    // MAX_POWER is raised, time a full raise in LiftTuner and set this to about twice that.
    public static double MOVE_TIMEOUT_MS = 5000;
}
