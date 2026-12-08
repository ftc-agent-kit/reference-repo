package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.lib.hardware.CachedServo;
import org.firstinspires.ftc.teamcode.robot.constants.ClawConstants;

import io.github.kleongf.cubelib.robot.Subsystem;

public class Claw implements Subsystem {
    private final CachedServo servo;
    private boolean open = false;

    public Claw(HardwareMap hardwareMap) {
        this(hardwareMap.get(Servo.class, ClawConstants.SERVO_NAME));
    }

    public Claw(Servo servo) {
        this.servo = new CachedServo(servo);
    }

    public void open() {
        open = true;
    }

    public void close() {
        open = false;
    }

    public boolean isOpen() {
        return open;
    }

    // The first position goes out in the first loop after play, not at init. The hub sends a servo
    // no signal before its first position, so the claw does not move during init. Keep it that way.
    @Override
    public void periodic() {
        servo.setPosition(open ? ClawConstants.OPEN_POSITION : ClawConstants.CLOSED_POSITION);
    }
}
