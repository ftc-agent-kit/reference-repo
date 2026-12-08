package org.firstinspires.ftc.teamcode.robot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.pedropathing.math.Pose;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Drives {@link Handoff} the way an OpMode's init does. Plain objects stand in for the hubs: an OpMode
 * after Restart Robot gets new hub objects, one in the same robot start gets the same ones.
 */
public class HandoffTest {
    private final Map<String, Object> blackboard = new HashMap<>();
    private final List<Object> hubs = Arrays.asList(new Object(), new Object());
    private final Pose start = new Pose(135, 36, Math.toRadians(180));
    private final Pose park = new Pose(124, 60, Math.toRadians(90));

    private int liftZeroes;
    private final List<Pose> posesSet = new ArrayList<>();

    private Handoff handoffOn(List<?> hubs) {
        return new Handoff(blackboard, hubs, () -> liftZeroes++, posesSet::add);
    }

    private Pose lastPoseSet() {
        return posesSet.get(posesSet.size() - 1);
    }

    @Test
    public void withNothingSavedItZeroesTheLiftAndSetsTheStartPose() {
        Handoff handoff = handoffOn(hubs);
        handoff.keepOrStartFresh(start);
        assertFalse(handoff.kept());
        assertEquals(1, liftZeroes);
        assertSame(start, lastPoseSet());
    }

    @Test
    public void onTheSameHubsItKeepsTheCountAndTheSavedPose() {
        handoffOn(hubs).startFresh(start);
        handoffOn(hubs).save(park);
        liftZeroes = 0;

        Handoff next = handoffOn(hubs);
        next.keepOrStartFresh(start);
        assertTrue(next.kept());
        assertEquals(0, liftZeroes);
        assertSame(park, lastPoseSet());
    }

    @Test
    public void theSameHubsInAnotherOrderStillMatch() {
        handoffOn(hubs).save(park);
        List<Object> reversed = new ArrayList<>(hubs);
        Collections.reverse(reversed);

        Handoff next = handoffOn(reversed);
        next.keepOrStartFresh(start);
        assertTrue(next.kept());
    }

    @Test
    public void afterTheHubsAreRebuiltItStartsFresh() {
        handoffOn(hubs).save(park);

        Handoff afterRestart = handoffOn(Arrays.asList(new Object(), new Object()));
        afterRestart.keepOrStartFresh(start);
        assertFalse(afterRestart.kept());
        assertEquals(1, liftZeroes);
        assertSame(start, lastPoseSet());
    }

    @Test
    public void withNoHubsItAlwaysStartsFresh() {
        handoffOn(Collections.emptyList()).save(park);

        Handoff next = handoffOn(Collections.emptyList());
        next.keepOrStartFresh(start);
        assertFalse(next.kept());
        assertEquals(1, liftZeroes);
    }

    @Test
    public void aPoseSavedWithNoHubIsNotKept() {
        // A saved hub that was garbage collected reads as no hub, the same as this save.
        handoffOn(Collections.emptyList()).save(park);

        Handoff next = handoffOn(hubs);
        next.keepOrStartFresh(start);
        assertFalse(next.kept());
    }

    @Test
    public void startingFreshByHandOverridesAKeptPose() {
        handoffOn(hubs).save(park);
        Handoff handoff = handoffOn(hubs);
        handoff.keepOrStartFresh(start);
        assertTrue(handoff.kept());

        handoff.startFresh(start);
        assertFalse(handoff.kept());
        assertEquals(1, liftZeroes);
        assertSame(start, lastPoseSet());

        handoffOn(hubs).keepOrStartFresh(start);
        assertSame(start, lastPoseSet());
    }

    @Test
    public void aLiftZeroThatFailsLeavesNothingToKeep() {
        Handoff failing = new Handoff(blackboard, hubs, () -> {
            throw new IllegalStateException("lift motor missing");
        }, posesSet::add);
        try {
            failing.startFresh(start);
            fail("the zero should have thrown");
        } catch (IllegalStateException expected) {
            // The OpMode's init stops here.
        }

        Handoff next = handoffOn(hubs);
        next.keepOrStartFresh(start);
        assertFalse(next.kept());
        assertEquals(1, liftZeroes);
    }

    @Test
    public void theLatestSaveWins() {
        handoffOn(hubs).save(new Pose(108, 36, Math.toRadians(180)));
        handoffOn(hubs).save(park);

        handoffOn(hubs).keepOrStartFresh(start);
        assertSame(park, lastPoseSet());
    }

    @Test
    public void afterForgetTheNextOpModeStartsFresh() {
        handoffOn(hubs).startFresh(start);
        Handoff.forget(blackboard);
        liftZeroes = 0;

        Handoff next = handoffOn(hubs);
        next.keepOrStartFresh(start);
        assertFalse(next.kept());
        assertEquals(1, liftZeroes);
    }

    @Test
    public void initLinesSayWhichChoiceWasMade() {
        Handoff first = handoffOn(hubs);
        first.keepOrStartFresh(start);
        assertTrue(first.initLines().get(0).startsWith("Started fresh"));

        Handoff next = handoffOn(hubs);
        next.keepOrStartFresh(start);
        assertTrue(next.initLines().get(0).startsWith("Kept"));
    }
}
