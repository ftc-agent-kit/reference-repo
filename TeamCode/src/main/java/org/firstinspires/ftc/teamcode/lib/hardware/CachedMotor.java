package org.firstinspires.ftc.teamcode.lib.hardware;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

/**
 * A motor that sends a power to the hub only when it differs from the last one sent by at least
 * the tolerance. A command to stop always goes through.
 */
public class CachedMotor {
    private final DcMotorEx motor;
    private final double tolerance;
    private double lastPower = Double.NaN;

    public CachedMotor(DcMotorEx motor, double tolerance) {
        this.motor = motor;
        this.tolerance = tolerance;
    }

    public void setPower(double power) {
        // A NaN or infinite power comes from a bad calculation, so the motor stops.
        if (!Double.isFinite(power)) power = 0;

        boolean firstWrite = Double.isNaN(lastPower);
        boolean stopping = power == 0 && lastPower != 0;
        if (firstWrite || stopping || Math.abs(power - lastPower) >= tolerance) {
            motor.setPower(power);
            lastPower = power;
        }
    }

    /** Comes from the bulk read when {@link BulkRead} is in use. */
    public int getCurrentPosition() {
        return motor.getCurrentPosition();
    }

    /**
     * Stops the motor, sets the encoder count to zero, and leaves the motor in RUN_WITHOUT_ENCODER.
     * The stop comes first because the hub sends the last power again after each mode change.
     */
    public void resetEncoder() {
        motor.setPower(0);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        lastPower = 0;
    }
}
