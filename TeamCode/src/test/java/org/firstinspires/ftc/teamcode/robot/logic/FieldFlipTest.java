package org.firstinspires.ftc.teamcode.robot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import com.pedropathing.math.Pose;

import org.junit.Test;

import io.github.kleongf.cubelib.field.Alliance;

public class FieldFlipTest {
    private static final double EPSILON = 1e-9;

    @Test
    public void blueIsUnchanged() {
        Pose blue = new Pose(135, 36, Math.toRadians(180));
        assertSame(blue, FieldFlip.forAlliance(blue, Alliance.BLUE));
    }

    @Test
    public void redIsBlueRotatedAboutTheFieldCentre() {
        Pose red = FieldFlip.forAlliance(new Pose(135, 36, Math.toRadians(180)), Alliance.RED);
        assertEquals(9, red.x(), EPSILON);
        assertEquals(108, red.y(), EPSILON);
        assertEquals(0, red.heading(), EPSILON);
    }

    @Test
    public void headingTurnsHalfAWayAndWraps() {
        Pose red = FieldFlip.forAlliance(new Pose(72, 72, Math.toRadians(270)), Alliance.RED);
        assertEquals(Math.toRadians(90), red.heading(), EPSILON);
    }

    @Test
    public void theFieldCentreMapsToItself() {
        Pose red = FieldFlip.forAlliance(new Pose(72, 72, 0), Alliance.RED);
        assertEquals(72, red.x(), EPSILON);
        assertEquals(72, red.y(), EPSILON);
    }

    @Test
    public void flippingTwiceGivesBackTheOriginalPose() {
        Pose blue = new Pose(124, 60, Math.toRadians(90));
        Pose back = FieldFlip.forAlliance(FieldFlip.forAlliance(blue, Alliance.RED), Alliance.RED);
        assertEquals(blue.x(), back.x(), EPSILON);
        assertEquals(blue.y(), back.y(), EPSILON);
        assertEquals(blue.heading(), back.heading(), EPSILON);
    }
}
