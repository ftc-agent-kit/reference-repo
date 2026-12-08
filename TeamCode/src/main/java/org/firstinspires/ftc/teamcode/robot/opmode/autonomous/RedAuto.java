package org.firstinspires.ftc.teamcode.robot.opmode.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import io.github.kleongf.cubelib.field.Alliance;

@Autonomous(name = "Red Auto", group = "Competition")
public class RedAuto extends MainAuto {
    public RedAuto() {
        super(Alliance.RED);
    }
}
