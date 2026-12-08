package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Runs an OpMode off the robot. The SDK's {@code OpMode} builds without a robot; it only lacks a
 * gamepad, and its telemetry would go nowhere. {@code OpMode.blackboard} is shared by every test,
 * so a test that uses it clears it first.
 */
public final class OpModes {
    private OpModes() {}

    /** Gives the OpMode a still gamepad and a telemetry that records each call. */
    public static Recorder prepare(OpMode opMode) {
        Recorder telemetry = new Recorder();
        opMode.telemetry = telemetry.fake(Telemetry.class);
        opMode.gamepad1 = new Gamepad();
        return telemetry;
    }

    /**
     * Presses buttons on gamepad 1 the way the Driver Station does, so the next {@code ...WasPressed()}
     * check sees one press. Setting a button's field alone does not count as a press.
     */
    public static void press(OpMode opMode, Consumer<Gamepad> buttons) {
        Gamepad pressed = new Gamepad();
        buttons.accept(pressed);
        opMode.gamepad1.copy(pressed);
    }

    /** Every line added with {@code addLine}, in order. */
    public static List<String> lines(Recorder telemetry) {
        List<String> lines = new ArrayList<>();
        for (Object line : telemetry.arguments("addLine")) lines.add((String) line);
        return lines;
    }

    /** The value last shown with {@code addData} under the caption, or null. */
    public static Object data(Recorder telemetry, String caption) {
        Object found = null;
        for (Object[] args : telemetry.argumentLists("addData")) if (caption.equals(args[0])) found = args[1];
        return found;
    }

    /** The last line that starts with the given words, or null. */
    public static String lastLineStartingWith(Recorder telemetry, String words) {
        String found = null;
        for (String line : lines(telemetry)) if (line.startsWith(words)) found = line;
        return found;
    }
}
