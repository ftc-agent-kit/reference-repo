package org.firstinspires.ftc.teamcode.robot.opmode.tuning;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.lib.hardware.BulkRead;
import org.firstinspires.ftc.teamcode.robot.constants.LiftConstants;
import org.firstinspires.ftc.teamcode.robot.logic.Handoff;
import org.firstinspires.ftc.teamcode.robot.subsystems.Lift;

/**
 * Drives the lift to set targets and tunes its gains in FTC Dashboard under LiftConstants. Run
 * Lift Encoder Check first, as the README's first-run steps say. Init zeroes the encoder, so init
 * with the lift resting on its bottom stop. Init also makes the next teleop start fresh.
 *
 * <p>Init sends no power. After play the lift is powered, so keep hands off it from Init on. Dpad
 * right raises the target by STEP_IN, dpad up sends it to SCORE_IN, dpad down to the bottom. Graph
 * "height" against "target".
 *
 * <p>Press dpad down before you stop.
 */
@TeleOp(name = "Lift Tuner", group = "Tuning")
public class LiftTuner extends OpMode {
    private BulkRead bulkRead;
    private Lift lift;

    // A unit test replaces these three with stand-ins.
    protected BulkRead buildBulkRead() {
        return new BulkRead(hardwareMap);
    }

    protected Lift buildLift() {
        return new Lift(hardwareMap);
    }

    protected Telemetry dashboardTelemetry() {
        return FtcDashboard.getInstance().getTelemetry();
    }

    @Override
    public void init() {
        telemetry = new MultipleTelemetry(telemetry, dashboardTelemetry());
        bulkRead = buildBulkRead();
        lift = buildLift();
        lift.resetEncoder();
        Handoff.forget(blackboard);
    }

    @Override
    public void init_loop() {
        bulkRead.clearCache();
        lift.read();
        telemetry.addData("height", lift.height());
        telemetry.update();
    }

    @Override
    public void loop() {
        if (gamepad1.dpadRightWasPressed()) lift.setTarget(lift.target() + LiftConstants.STEP_IN);
        if (gamepad1.dpadUpWasPressed()) lift.setTarget(LiftConstants.SCORE_IN);
        if (gamepad1.dpadDownWasPressed()) lift.setTarget(LiftConstants.BOTTOM_IN);

        bulkRead.clearCache();
        lift.periodic();

        telemetry.addData("height", lift.height());
        telemetry.addData("target", lift.target());
        if (lift.cut() != Lift.Cut.NONE) telemetry.addLine(lift.cut().message);
        telemetry.update();
    }
}
