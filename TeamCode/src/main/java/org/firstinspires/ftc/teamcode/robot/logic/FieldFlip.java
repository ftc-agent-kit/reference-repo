package org.firstinspires.ftc.teamcode.robot.logic;

import com.pedropathing.math.Pose;

import io.github.kleongf.cubelib.field.Alliance;
import io.github.kleongf.cubelib.field.Flipper;

/**
 * Turns a blue-alliance pose into the same pose for the given alliance. This season's field is
 * rotationally symmetric (Competition Manual, Figure 9-2 and TU12), so red is blue rotated 180
 * degrees about the field centre: x, y and heading all change. A mirror field needs
 * {@link Flipper#mirrorX} or {@link Flipper#mirrorY} here instead, and nowhere else.
 */
public final class FieldFlip {
    public static final double FIELD_SIZE_IN = 144;

    private static final Flipper FLIPPER = Flipper.rotate180(FIELD_SIZE_IN, FIELD_SIZE_IN);

    private FieldFlip() {}

    public static Pose forAlliance(Pose bluePose, Alliance alliance) {
        if (alliance == Alliance.BLUE) return bluePose;
        return new Pose(
                FLIPPER.flipX(bluePose.x()),
                FLIPPER.flipY(bluePose.y()),
                FLIPPER.flipHeading(bluePose.heading()));
    }
}
