package org.firstinspires.ftc.teamcode.lib.hardware;

import static org.junit.Assert.assertEquals;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.testing.Recorder;
import org.junit.Test;

import java.util.Arrays;

public class CachedMotorTest {
    private final Recorder recorder = new Recorder();
    private final CachedMotor motor = new CachedMotor(recorder.fake(DcMotorEx.class), 0.01);

    @Test
    public void theFirstPowerIsSentEvenWhenItIsZero() {
        motor.setPower(0);
        assertEquals(1, recorder.count("setPower"));
    }

    @Test
    public void anUnchangedPowerIsSentOnce() {
        for (int i = 0; i < 10; i++) motor.setPower(0.5);
        assertEquals(1, recorder.count("setPower"));
    }

    @Test
    public void aChangeSmallerThanTheToleranceIsSkipped() {
        motor.setPower(0.5);
        motor.setPower(0.505);
        assertEquals(1, recorder.count("setPower"));
    }

    @Test
    public void aChangeOfAtLeastTheToleranceIsSent() {
        motor.setPower(0.5);
        motor.setPower(0.52);
        assertEquals(2, recorder.count("setPower"));
        assertEquals(0.52, (double) recorder.lastArgument("setPower"), 0);
    }

    @Test
    public void stoppingIsSentEvenWithinTheTolerance() {
        motor.setPower(0.004);
        motor.setPower(0);
        assertEquals(2, recorder.count("setPower"));
        assertEquals(0.0, (double) recorder.lastArgument("setPower"), 0);
    }

    @Test
    public void aPowerThatIsNotANumberStopsTheMotor() {
        motor.setPower(0.5);
        motor.setPower(Double.NaN);
        assertEquals(2, recorder.count("setPower"));
        assertEquals(0.0, (double) recorder.lastArgument("setPower"), 0);
    }

    @Test
    public void anInfinitePowerStopsTheMotor() {
        motor.setPower(0.5);
        motor.setPower(Double.POSITIVE_INFINITY);
        assertEquals(0.0, (double) recorder.lastArgument("setPower"), 0);
    }

    @Test
    public void aNegativeInfinitePowerStopsTheMotor() {
        motor.setPower(0.5);
        motor.setPower(Double.NEGATIVE_INFINITY);
        assertEquals(0.0, (double) recorder.lastArgument("setPower"), 0);
    }

    @Test
    public void anEncoderResetStopsTheMotorBeforeTheModeChanges() {
        motor.setPower(0.5);
        motor.resetEncoder();
        assertEquals(Arrays.asList("setPower", "setPower", "setMode", "setMode"), recorder.calls());
        assertEquals(Arrays.asList(0.5, 0.0), recorder.arguments("setPower"));
        assertEquals(
                Arrays.asList(DcMotor.RunMode.STOP_AND_RESET_ENCODER, DcMotor.RunMode.RUN_WITHOUT_ENCODER),
                recorder.arguments("setMode"));
    }

    @Test
    public void thePowerIsSentAgainAfterAnEncoderReset() {
        motor.setPower(0.5);
        motor.resetEncoder();
        motor.setPower(0.5);
        assertEquals(0.5, (double) recorder.lastArgument("setPower"), 0);
    }
}
