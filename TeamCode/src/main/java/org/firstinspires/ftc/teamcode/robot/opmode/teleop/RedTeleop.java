package org.firstinspires.ftc.teamcode.robot.opmode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import io.github.kleongf.cubelib.field.Alliance;

@TeleOp(name = "Red TeleOp", group = "Competition")
public class RedTeleop extends MainTeleop {
    public RedTeleop() {
        super(Alliance.RED);
    }
}
