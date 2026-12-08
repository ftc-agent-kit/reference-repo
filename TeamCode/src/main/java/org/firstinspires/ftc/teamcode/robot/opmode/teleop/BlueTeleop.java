package org.firstinspires.ftc.teamcode.robot.opmode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import io.github.kleongf.cubelib.field.Alliance;

@TeleOp(name = "Blue TeleOp", group = "Competition")
public class BlueTeleop extends MainTeleop {
    public BlueTeleop() {
        super(Alliance.BLUE);
    }
}
