package org.firstinspires.ftc.teamcode.robot.opmode.tuning;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.lib.hardware.BulkRead;
import org.firstinspires.ftc.teamcode.robot.logic.Handoff;
import org.firstinspires.ftc.teamcode.robot.subsystems.Lift;

/**
 * Shows the lift's height and never powers the lift, in Init or after play. Init zeroes the
 * encoder, so init with the lift resting on its bottom stop. Raise the lift by hand and "height"
 * must go up. Init also makes the next teleop start fresh.
 *
 * <p>The SDK gives every motor zero power at each init, and {@link Lift} sets the lift motor to
 * brake, so the lift resists a hand and sinks slowly when let go.
 */
@TeleOp(name = "Lift Encoder Check", group = "Tuning")
public class LiftEncoderCheck extends OpMode {
    private BulkRead bulkRead;
    private Lift lift;

    // A unit test replaces these two with stand-ins.
    protected BulkRead buildBulkRead() {
        return new BulkRead(hardwareMap);
    }

    protected Lift buildLift() {
        return new Lift(hardwareMap);
    }

    @Override
    public void init() {
        bulkRead = buildBulkRead();
        lift = buildLift();
        lift.resetEncoder();
        Handoff.forget(blackboard);
    }

    @Override
    public void init_loop() {
        show();
    }

    @Override
    public void loop() {
        show();
    }

    private void show() {
        bulkRead.clearCache();
        lift.read();
        telemetry.addData("height (in)", lift.height());
        telemetry.addLine("This OpMode never powers the lift.");
        telemetry.update();
    }
}
