package org.firstinspires.ftc.teamcode.robot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LiftMathTest {
    @Test
    public void ticksConvertToInches() {
        assertEquals(2.0, LiftMath.ticksToInches(200, 100), 1e-9);
    }

    @Test
    public void targetsOutsideTheTravelAreClamped() {
        assertEquals(0, LiftMath.clampTarget(-3, 0, 24), 0);
        assertEquals(24, LiftMath.clampTarget(30, 0, 24), 0);
        assertEquals(12, LiftMath.clampTarget(12, 0, 24), 0);
    }

    @Test
    public void atTargetIncludesTheToleranceEdge() {
        assertTrue(LiftMath.atTarget(19.5, 20, 0.5));
        assertFalse(LiftMath.atTarget(19.4, 20, 0.5));
    }

    @Test
    public void restingOnBottomNeedsBothABottomTargetAndALowLift() {
        assertTrue(LiftMath.restingOnBottom(0.2, 0, 0, 0.5));
        assertFalse(LiftMath.restingOnBottom(3, 0, 0, 0.5));
        assertFalse(LiftMath.restingOnBottom(0.2, 20, 0, 0.5));
    }

    @Test
    public void powerAddsGravityAndIsCapped() {
        assertEquals(0.3, LiftMath.power(0.2, 0.1, 1.0, false), 1e-9);
        assertEquals(1.0, LiftMath.power(5, 0.1, 1.0, false), 0);
        assertEquals(-1.0, LiftMath.power(-5, 0.1, 1.0, false), 0);
    }

    @Test
    public void offGetsNoPower() {
        assertEquals(0, LiftMath.power(0.2, 0.1, 1.0, true), 0);
    }

    @Test
    public void aNegativeCapGivesNoPower() {
        assertEquals(0, LiftMath.power(0.5, 0.1, -0.5, false), 0);
        assertEquals(0, LiftMath.power(-0.5, 0.1, -0.5, false), 0);
    }

    @Test
    public void aCapAboveOneIsHeldToOne() {
        assertEquals(1.0, LiftMath.power(5, 0.1, 3.0, false), 0);
        assertEquals(-1.0, LiftMath.power(-5, 0.1, 3.0, false), 0);
    }

    @Test
    public void outsideTravelIsBeyondTheMarginAtEitherEnd() {
        assertTrue(LiftMath.outsideTravel(25.1, 0, 24, 1));
        assertTrue(LiftMath.outsideTravel(-1.1, 0, 24, 1));
        assertFalse(LiftMath.outsideTravel(25, 0, 24, 1));
        assertFalse(LiftMath.outsideTravel(-1, 0, 24, 1));
        assertFalse(LiftMath.outsideTravel(12, 0, 24, 1));
    }

    @Test
    public void atCapIsTheCappedPowerEitherWay() {
        assertTrue(LiftMath.atCap(0.3, 0.3));
        assertTrue(LiftMath.atCap(-0.3, 0.3));
        assertFalse(LiftMath.atCap(0.29, 0.3));
        assertTrue(LiftMath.atCap(1.0, 3.0));
        assertFalse(LiftMath.atCap(0, 0));
    }
}
