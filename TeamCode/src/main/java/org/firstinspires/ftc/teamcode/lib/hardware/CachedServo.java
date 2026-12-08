package org.firstinspires.ftc.teamcode.lib.hardware;

import com.qualcomm.robotcore.hardware.Servo;

/** A servo that sends a position to the hub only when it differs from the last one sent. */
public class CachedServo {
    private final Servo servo;
    private double lastPosition = Double.NaN;

    public CachedServo(Servo servo) {
        this.servo = servo;
    }

    public void setPosition(double position) {
        // NaN never equals anything, so the first position always goes out and powers the servo.
        if (position != lastPosition) {
            servo.setPosition(position);
            lastPosition = position;
        }
    }
}
