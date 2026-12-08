package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.lib.hardware.BulkRead;
import org.firstinspires.ftc.teamcode.robot.logic.Handoff;
import org.firstinspires.ftc.teamcode.robot.subsystems.Claw;
import org.firstinspires.ftc.teamcode.robot.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.robot.subsystems.Lift;

import java.util.Map;

import io.github.kleongf.cubelib.robot.Robot;

/**
 * The whole robot. Call {@link #periodic()} once per OpMode loop: it clears the bulk cache, updates
 * each subsystem once, then runs the scheduled commands. Do not call a subsystem's periodic
 * yourself, or it runs twice in that loop.
 */
public class ExampleRobot extends Robot {
    public final Drivetrain drivetrain;
    public final Lift lift;
    public final Claw claw;

    private final BulkRead bulkRead;

    public ExampleRobot(HardwareMap hardwareMap) {
        this(new BulkRead(hardwareMap), new Drivetrain(hardwareMap), new Lift(hardwareMap), new Claw(hardwareMap));
    }

    public ExampleRobot(BulkRead bulkRead, Drivetrain drivetrain, Lift lift, Claw claw) {
        this.bulkRead = bulkRead;
        this.drivetrain = drivetrain;
        this.lift = lift;
        this.claw = claw;
        register(drivetrain, lift, claw);
    }

    /** The handoff between OpModes, wired to this robot's hubs, lift and drivetrain. */
    public Handoff handoff(Map<String, Object> blackboard) {
        return new Handoff(blackboard, bulkRead.hubs(), lift::resetEncoder, drivetrain::setPose);
    }

    /** For init_loop: reads the lift's height and moves nothing. */
    public void readLift() {
        bulkRead.clearCache();
        lift.read();
    }

    @Override
    public void periodic() {
        bulkRead.clearCache();
        super.periodic();
    }
}
