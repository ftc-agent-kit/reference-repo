package org.firstinspires.ftc.teamcode.robot.opmode.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import io.github.kleongf.cubelib.field.Alliance;

@Autonomous(name = "Blue Auto", group = "Competition")
public class BlueAuto extends MainAuto {
    public BlueAuto() {
        super(Alliance.BLUE);
    }
}
