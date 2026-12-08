package org.firstinspires.ftc.teamcode.robot.logic;

import com.pedropathing.math.Pose;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Decides at init whether this OpMode keeps the last OpMode's pose and lift count, or starts fresh.
 *
 * <p>The SDK's {@code blackboard} keeps its contents until the app closes. The lift's encoder count
 * lasts only until the hubs are reset, and Restart Robot resets them and makes new hub objects. So
 * the pose is saved together with one of the hubs it was saved on. A saved hub that is not one of
 * this OpMode's hubs means the count may be gone, and the OpMode starts fresh.
 *
 * <p>A pose is saved only after the lift was zeroed on the same hubs, so a kept pose also means
 * the lift's count is good.
 */
public final class Handoff {
    private static final String KEY = "handoff";

    /** The pose and the hub it was saved on, in one object so they cannot disagree. */
    private static final class Saved {
        final Pose pose;
        // Weak, so a saved hub does not keep the old hardware alive after Restart Robot.
        final WeakReference<Object> hub;

        Saved(Pose pose, Object hub) {
            this.pose = pose;
            this.hub = new WeakReference<>(hub);
        }
    }

    private final Map<String, Object> blackboard;
    private final List<?> hubs;
    private final Runnable zeroLift;
    private final Consumer<Pose> setPose;
    private boolean kept;

    public Handoff(Map<String, Object> blackboard, List<?> hubs, Runnable zeroLift, Consumer<Pose> setPose) {
        this.blackboard = blackboard;
        this.hubs = hubs;
        this.zeroLift = zeroLift;
        this.setPose = setPose;
    }

    /**
     * Drops the saved pose, so the next OpMode starts fresh. An OpMode that zeroes the lift without
     * a Handoff, such as a tuner, calls it, because the saved pose no longer goes with the lift's count.
     */
    public static void forget(Map<String, Object> blackboard) {
        blackboard.remove(KEY);
    }

    /** Keeps the saved pose and the lift's count if they were saved on these hubs. Otherwise starts fresh. */
    public void keepOrStartFresh(Pose start) {
        Object saved = blackboard.get(KEY);
        if (saved instanceof Saved && savedOnTheseHubs((Saved) saved)) {
            kept = true;
            setPose.accept(((Saved) saved).pose);
        } else {
            startFresh(start);
        }
    }

    /**
     * Zeroes the lift and sets the start pose. The lift must rest on its bottom stop and the robot
     * must sit on the start pose.
     */
    public void startFresh(Pose start) {
        kept = false;
        zeroLift.run();
        setPose.accept(start);
        save(start);
    }

    /** True when this OpMode kept the last OpMode's pose and lift count. */
    public boolean kept() {
        return kept;
    }

    /** The lines an OpMode shows during Init, saying which choice was made and when it is right. */
    public List<String> initLines() {
        if (kept) {
            return Arrays.asList(
                    "Kept the pose and lift count from the last OpMode.",
                    "Robot moved by hand? Put it on the start pose, lift on its stop, and press BACK.");
        }
        return Arrays.asList(
                "Started fresh: the lift is zeroed where it is and the robot is on the start pose.",
                "That is right only if the lift sits on its bottom stop and the robot on the start pose.");
    }

    /** Call every loop, so the pose left behind is the latest. */
    public void save(Pose pose) {
        blackboard.put(KEY, new Saved(pose, hubs.isEmpty() ? null : hubs.get(0)));
    }

    private boolean savedOnTheseHubs(Saved saved) {
        // A cleared reference gives null, which matches no hub.
        Object hub = saved.hub.get();
        for (Object current : hubs) {
            if (current == hub) return true;
        }
        return false;
    }
}
