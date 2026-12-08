package org.firstinspires.ftc.teamcode.lib.hardware;

import static org.junit.Assert.assertEquals;

import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.testing.Recorder;
import org.junit.Test;

public class CachedServoTest {
    private final Recorder recorder = new Recorder();
    private final CachedServo servo = new CachedServo(recorder.fake(Servo.class));

    @Test
    public void theFirstPositionIsSentEvenWhenItIsZero() {
        servo.setPosition(0);
        assertEquals(1, recorder.count("setPosition"));
    }

    @Test
    public void anUnchangedPositionIsSentOnce() {
        for (int i = 0; i < 10; i++) servo.setPosition(0.3);
        assertEquals(1, recorder.count("setPosition"));
    }

    @Test
    public void aNewPositionIsSent() {
        servo.setPosition(0.3);
        servo.setPosition(0.65);
        assertEquals(2, recorder.count("setPosition"));
        assertEquals(0.65, (double) recorder.lastArgument("setPosition"), 0);
    }
}
