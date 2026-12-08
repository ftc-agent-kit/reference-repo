# Reference Repo

This is the FTC Agent Kit's Reference Repo. It is an Android Studio project for a made-up robot with a mecanum drivetrain, a lift and a claw. There is no game element and no scoring logic. Every one of the Kit's twelve Practices shows up here as working code.

Use it in two ways:

- **To start a new Team Repo.** Copy the project, replace the robot in `TeamCode/.../robot/`, and clear `ROBOT.md`.
- **As the example a Practice points to.** The table below gives the file and lines for each Practice.

## What it is built on

| Library | Version |
|---|---|
| FTC SDK | 12.0.0 |
| Pedro Pathing | `com.pedropathing:revhub:3.0.2` and `com.pedropathing:tuning:1.0.3` |
| CubeLib | `com.github.kleongf:Cubelib:7692281`, through JitPack |
| FTC Dashboard | `com.acmerobotics.dashboard:dashboard:0.6.0` |

The skeleton is the official FTC SDK 12.0.0 project, as used by the Pedro Pathing quickstart. The sample OpModes, `.github` and the docs media were removed. The dependencies are in `build.dependencies.gradle`.

## Build and test

You need Java 17 and the Android SDK. Point Gradle at the SDK with `ANDROID_HOME` or a `local.properties` file holding `sdk.dir`.

```sh
./gradlew :TeamCode:testDebugUnitTest   # unit tests, no robot needed
./gradlew assembleDebug                 # builds the robot controller app
```

The unit tests run on your computer. They use stand-in hardware from `TeamCode/src/test/.../testing/`. `Recorder.java` counts every call a device receives. `FakeRobot.java` builds the whole robot from recorders, so a test can run an OpMode's Init, play and loop.

## Layout

```
ROBOT.md                    the Robot Manifest: physical facts the code can't show
build.dependencies.gradle   SDK, Pedro Pathing, CubeLib, FTC Dashboard
TeamCode/src/main/java/org/firstinspires/ftc/teamcode/
  lib/hardware/             season-agnostic: BulkRead, CachedMotor, CachedServo
  robot/                    this season's robot
    ExampleRobot.java       registers the subsystems and runs the loop
    constants/              hardware names and tunables, one file per subsystem
    subsystems/             Drivetrain, Lift, Claw
    commands/               ScoreCommand
    logic/                  LiftMath, StallCut, FieldFlip, Handoff: pure logic, unit-tested
    opmode/teleop/          MainTeleop with Blue and Red wrappers
    opmode/autonomous/      MainAuto with Blue and Red wrappers
    opmode/tuning/          LiftEncoderCheck, LiftTuner
  pedro/                    Pedro Pathing's Constants, Tuning and tuner procedures
TeamCode/src/test/java/org/firstinspires/ftc/teamcode/
  lib/hardware/             CachedMotorTest, CachedServoTest
  robot/                    ExampleRobotLoopTest, ExampleRobotInitTest, commands/ScoreCommandTest, subsystems/LiftTest
  robot/logic/              LiftMathTest, StallCutTest, FieldFlipTest, HandoffTest
  robot/opmode/             teleop/MainTeleopTest, autonomous/MainAutoTest, tuning/LiftTuningOpModesTest
  pedro/                    ConstantsTest
  testing/                  Recorder, FakeRobot, OpModes: stand-in hardware for the tests
```

## The Practices in this repo

In the table, `main/` stands for `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/` and `test/` stands for `TeamCode/src/test/java/org/firstinspires/ftc/teamcode/`.

| # | Practice | Where it is shown |
|---|---|---|
| 1 | Hardware names and tunables live in the subsystem's constants file and nowhere else, tuning OpModes included. | `main/robot/constants/LiftConstants.java` lines 8 to 44, `ClawConstants.java` lines 7 to 12, `DrivetrainConstants.java` lines 12 to 21. Pedro Pathing reads the drive names from `DrivetrainConstants` in `main/pedro/Constants.java` lines 32 to 35 and 44. The tuner `main/robot/opmode/tuning/LiftTuner.java` lines 62 to 64 reads `LiftConstants` and holds no values of its own. |
| 2 | Tunables are live-editable from Panels or FTC Dashboard. | `@Config` on `main/robot/constants/LiftConstants.java` line 6, `ClawConstants.java` line 5, `DrivetrainConstants.java` line 10, `FieldConstants.java` line 11. `main/robot/subsystems/Lift.java` lines 97 to 99 read the gains every loop so an edit takes effect at once. The drive names in `DrivetrainConstants` are the exception: `pedro/Constants` copies them once, so an edit to a name needs a rebuild. |
| 3 | Each device has one owning subsystem. Callers set a wanted state and the subsystem does the writing. | `main/robot/subsystems/Claw.java` lines 23 to 40: `open()` and `close()` set a flag and `periodic()` writes the servo. `Lift.java` lines 70 to 73 and 93 to 110. `Drivetrain.java` lines 28 to 34 and 56 to 59. |
| 4 | Each subsystem updates exactly once per loop. | `main/robot/ExampleRobot.java` lines 36 and 50 to 54 register the subsystems with CubeLib, which runs each one's `periodic()` once per `robot.periodic()`. Proven by `test/robot/ExampleRobotLoopTest.java` lines 74 to 80, 83 to 85 and 88 to 90. |
| 5 | Hub reads are bulk reads, with the cache cleared once per loop. | `main/lib/hardware/BulkRead.java` lines 22 and 35 to 39. `main/robot/ExampleRobot.java` line 52 clears the cache before anything reads. `test/robot/ExampleRobotLoopTest.java` lines 74 to 80 prove that the clear comes once per loop, before any subsystem updates. No test proves that `BulkRead` puts each hub in MANUAL mode or clears every hub: the test replaces `BulkRead`, because a hub cannot run off the robot. |
| 6 | Hardware writes are skipped when the value has not changed. | `main/lib/hardware/CachedMotor.java` lines 20 to 30, `CachedServo.java` lines 14 to 20. Proven by `test/lib/hardware/CachedMotorTest.java` lines 23 to 34, `CachedServoTest.java` lines 21 to 24, and `test/robot/ExampleRobotLoopTest.java` lines 93 to 100. |
| 7 | Nothing in the loop blocks. | Every OpMode in `main/robot/` is an iterative `OpMode` with no sleep or wait loop. `main/robot/opmode/autonomous/MainAuto.java` lines 52 to 61 build the routine as a CubeLib state machine that lines 81 to 82 step once per loop. Pedro Pathing's tuners in `main/pedro/` are not part of this: they are `LinearOpMode`s with their own wait loops. One more wait is outside this repo's code: Pedro Pathing's Pinpoint localizer sleeps 500 ms once, at init, as "From autonomous to teleop" shows. |
| 8 | A multi-step action is a command that declares the subsystems it needs. | `main/robot/commands/ScoreCommand.java` lines 20 to 40: three states, requiring the lift and the claw on line 38. The claw closes in an exit action on line 32, so a cancel never leaves it open. Proven by `test/robot/commands/ScoreCommandTest.java` lines 51 to 128. Lines 103 to 117 start a score, then schedule a command that needs only the lift, or only the claw, and check that the score is cancelled. Each test fails if `ScoreCommand` stops declaring that subsystem. Lines 83 to 96 check that a second score cancels the first and leaves the claw closed. |
| 9 | Logic used by both teleop and autonomous lives in one place. | `ScoreCommand` and `FieldFlip` are used by both `main/robot/opmode/teleop/MainTeleop.java` lines 53, 83 and 95 and `main/robot/opmode/autonomous/MainAuto.java` lines 45 to 51. `MainTeleop` and `MainAuto` are abstract OpModes. Each alliance's OpMode, such as `BlueTeleop`, is a short subclass that passes its alliance. |
| 10 | Pure logic is separated from hardware and unit-tested off the robot. | `main/robot/logic/LiftMath.java`, `StallCut.java`, `FieldFlip.java` and `Handoff.java` import no hardware classes. Tested by `test/robot/logic/LiftMathTest.java`, `StallCutTest.java`, `FieldFlipTest.java` and `HandoffTest.java`. |
| 11 | Season-agnostic code is kept apart from the season's robot code. | `main/lib/hardware/` imports nothing from `robot/` and can be copied to next season unchanged. This season's robot is all under `main/robot/`. |
| 12 | One flip function matches the season's field symmetry. | `main/robot/logic/FieldFlip.java` lines 17 and 21 to 27 rotate a blue pose 180 degrees about the field centre, changing x, y and heading. Poses are stored once, for blue, in `main/robot/constants/FieldConstants.java`. Proven by `test/robot/logic/FieldFlipTest.java` lines 21 to 49. |

## Controls

All controls are on gamepad 1.

**Blue TeleOp and Red TeleOp**

- **Left stick:** drive forward, back and sideways. Full stick gives half power, set by `DRIVE_SCALE` in `DrivetrainConstants`.
- **Right stick, left and right:** turn. Full stick gives 0.6 power, set by `TURN_SCALE`.
- **X:** score. The lift rises to 20 in, the claw opens and closes, and the lift comes down.
- **Y:** cancel a score. The claw closes.
- **A:** cancel a score and send the lift to the bottom.
- **Hold B:** the robot drives itself to the score pose. It can drive at full power. Let go of B to stop it.
- **BACK, during Init only:** start fresh. See "From autonomous to teleop".

**Lift Tuner**

- **Dpad right:** raise the target 2 in, set by `STEP_IN`.
- **Dpad up:** send the lift to 20 in, set by `SCORE_IN`.
- **Dpad down:** send the lift to the bottom.

**Lift Encoder Check, Blue Auto and Red Auto** have no controls.

## From autonomous to teleop

The lift has no limit switch. Its height comes from the encoder count, and the count is only right if it was zeroed with the lift on its bottom stop. `main/robot/logic/Handoff.java` decides at each init whether to keep the count and the pose from the last OpMode or to start fresh. A fresh start zeroes the lift where it is and sets the start pose.

- **Autonomous always starts fresh at init.** The lift sits on its bottom stop and the robot sits on the start pose.
- **Teleop keeps the last pose and count when the hubs have not been reset since they were saved.** That covers teleop after autonomous, and teleop stopped and run again in the same match. Otherwise teleop starts fresh.
- **Lift Encoder Check and Lift Tuner zero the lift at Init.** They also make the next teleop start fresh, so teleop never keeps a pose from before them.
- **Pressing BACK during teleop's Init starts fresh on purpose.** Use it after the robot was moved by hand, such as on a practice day. First put the robot on the start pose and the lift on its bottom stop.
- **During Init, teleop and autonomous say which one happened**, with the pose and the lift's height. Teleop also says when the lift is above the bottom, because it goes down on play. It says when the height reads below the bottom stop, because then the zero is wrong.

Each saved pose carries one of the hubs it was saved on. The SDK's `blackboard` keeps its contents until the app closes, but the lift's count lasts only until the hubs are reset.

- **Turning the robot off and on** closes the app, so the `blackboard` is empty and the next OpMode starts fresh.
- **Restart Robot** keeps the app and the `blackboard`. It closes the hardware, resets the hubs, which clears the encoder counts, and builds new hub objects. `Handoff` sees new hubs and starts fresh.

Keep the robot still at every init. Building the drivetrain builds Pedro Pathing's Pinpoint localizer, and its constructor calls `reset()`. In `com.pedropathing:revhub:3.0.2`, `PinpointLocalizer.reset()` is:

```java
if (resetMode == ResetMode.RESET_AND_RECALIBRATE_IMU) {
    pinpoint.resetPosAndIMU();
} else if (resetMode == ResetMode.RECALIBRATE_IMU) {
    pinpoint.recalibrateIMU();
}

try {
    Thread.sleep(500);
} catch (InterruptedException e) {
    throw new RuntimeException(e);
}
```

`PinpointConfig.resetMode` defaults to `RECALIBRATE_IMU`, and `pedro/Constants.java` does not change it. So every init recalibrates the Pinpoint's IMU, which needs the robot still, and init waits 500 ms.

## Two lift power cuts

`Lift` gives its motor no power in two cases. The Driver Station then shows a line that starts with "Lift power cut". Teleop, autonomous and Lift Tuner all show it.

- **The height reads outside the travel.** That means more than `LIMIT_MARGIN_IN`, 1 in, above `TOP_IN` or below `BOTTOM_IN`. The zero is wrong. Press Stop.
- **The lift stalls.** The power sits at `MAX_POWER` and the height moves less than `STALL_IN`, 0.25 in, for `STALL_MS`, 0.5 s. This happens when the lift pushes into a stop. The power stays off until a new target is set, such as a dpad press in Lift Tuner. Press Stop and look before you try again.

The lift has no homing yet. It cannot find its own bottom stop. These cuts only limit the damage a wrong zero does.

## How Pedro Pathing's tuners start and stop

Pedro Pathing's tuners in `pedro/Tuning.java` do not run from the Driver Station's OpMode list. This is what the code of `com.pedropathing:tuning:1.0.3` and FTC SDK 12.0.0 shows. None of it has been seen on a robot yet.

- **Where they run.** The robot app starts a web page on port 10158 of the Control Hub. Open it in a browser on a laptop joined to the robot's Wi-Fi. Pick a tuner there: Mecanum, Pinpoint, Foresight or Tests.
- **How a step starts.** Each step shows a box on the web page. When you confirm it, the tuner starts an OpMode called "Pedro Tuning" by itself. You do not press Init or play on the Driver Station. The robot moves at once, or about 1 s later in the Foresight and Tests steps.
- **How a step ends.** Most Foresight steps end by themselves, after a distance, a time or a speed. The table in step 3 says which. The web page cannot stop them. The Mecanum and Tests steps have a working stop button on the web page.
- **Stop on the Driver Station works for every step.** Ending the tuner on the web page, or closing the page, does the same. All three ask the SDK to stop the OpMode. The SDK then puts every hub in its fail-safe state and refuses every motor power other than zero until the next OpMode starts. That holds even when the tuner's own loop never checks for Stop. The evidence is `OpModeManagerImpl.callActiveOpModeStop` and `LynxModule.sendCommand` in the SDK, and `TuningSession` and `WebSocketServer` in the tuning library. If the tuner's loop does not end within about 1 s, the SDK restarts the robot app.

## First run on a robot

Do these in order, one at a time. Each step names the OpMode, what moves, how far, and when it moves. In every step that powers anything, keep hands clear of the robot and keep a finger on the Driver Station's Stop. Only step 4 asks for a hand on the lift, and in that step nothing is powered.

The constants hold made-up example values. Each group of them has a comment that says so. The first runs use low limits on purpose: `MAX_POWER` 0.3 for the lift, `DRIVE_SCALE` 0.5 for the sticks, and `FIRST_RUN_PATH_SPEED` 0.3 for paths in `pedro/Constants.java`.

1. **No OpMode. Nothing moves.** Put the robot on a stand with the wheels off the ground. Check that the names in the hub's configuration match `DrivetrainConstants`, `LiftConstants` and `ClawConstants`.
2. **No OpMode. Nothing moves.** Open FTC Dashboard and check that its Configuration panel lists the four constants classes.
3. **Pedro Pathing's tuners.** Read "How Pedro Pathing's tuners start and stop" first. Do the parts in this order.
    1. **Mecanum tuner, on the stand. One wheel at a time spins at half power until you stop it.** Keep the wheels off the ground. Enter the four motor names from `DrivetrainConstants`. Each motor spins at power 0.5 until you press stop on the web page or Stop on the Driver Station. Then the page asks whether it spun and which way. At the end, copy only the four direction lines into `drivetrainConfig` in `pedro/Constants.java`. Keep the name lines that read `DrivetrainConstants`. Deploy.
    2. **Pinpoint tuner, on the floor. No motor is powered. You push the robot by hand.** Enter `PINPOINT` as the name. The tuner asks you to push the robot forward, then left, then to spin it half a turn counterclockwise. If you pick custom pods, one more step asks you to push it a set distance, 48 in unless you change it. Each push ends when you press stop. Copy the printed lines into `localizerConfig` in `pedro/Constants.java`, but keep the name line that reads `DrivetrainConstants.PINPOINT`. Deploy.
    3. **Foresight tuner, on the floor. The robot drives itself, mostly at full power.** Do this only after parts 1 and 2, because it uses the directions in `pedro/Constants.java`. Put the robot on the floor with clear space around it and nobody near it. Each step starts when you confirm it on the web page. Every step drives on its own once it starts. The web page's stop button does not work in these steps, so use Driver Station Stop to end one early. The distances below that say "about" come from Pedro Pathing's example numbers, not from a robot.

        | Step | Power and motion | Ends when | Clear floor needed |
        |---|---|---|---|
        | Max Forward Velocity | Full power forward | It passes 48 in, then it stops and drifts. Stopping can take about 31 in. | 8 ft ahead |
        | Max Strafe Velocity | Full power left | It passes 48 in, then stops. Stopping can take about 13 in. | 6 ft to the left |
        | Forward Deceleration | Full power forward until 30 in/s, then it coasts | It is almost still. The step has no distance limit. Coasting takes about 5 in. | 4 ft ahead |
        | Strafe Deceleration | The same, to the left | The same | 4 ft to the left |
        | Heading Braking | Turns back and forth in place, 12 times, at 0.2 up to full power | After the 12 turns. Its loop also checks Stop. | 2 ft around the robot |
        | Heading Tuner | Spins in place at 0.4 | After 1.2 s | 2 ft around the robot |
        | Forward Braking | Forward and back at up to 0.7, over 36 in unless you change it | After its runs. It cuts power by itself past 60 in ahead (the distance plus 24 in) or 48 in sideways. Its loop also checks Stop. | 6 ft ahead, 2 ft behind and to each side |
        | Strafe Braking | Left and right at up to full power, over 36 in | After its runs. It cuts power by itself past 60 in to the left or 48 in ahead or behind. Its loop also checks Stop. | 6 ft to the left, 2 ft to the right, ahead and behind |
        | Forward Translational | 0.4 power. The tuner says it moves 12 to 24 in ahead. | After 1.2 s | 4 ft ahead |
        | Strafe Translational | 0.4 power. The tuner says it moves 12 to 24 in left and right. | After 1.2 s | 4 ft to each side |

        At the end, copy the printed values into `foresightConfig` in `pedro/Constants.java`. Keep the line `c.maxPathSpeed.set(FIRST_RUN_PATH_SPEED);`. The printed block does not have it, and the unit tests fail without it. Deploy.
    4. **Tests, on the floor. The robot drives a path or follows the sticks until you stop it.** Line, Curve and Interpolation follow a path back and forth over 48 in unless you change it, at the `FIRST_RUN_PATH_SPEED` limit. Each runs until you press stop. Localization and Driving drive from the gamepad at full stick power, with no `DRIVE_SCALE`. Odometry drives forward, then left, then turns, each at 0.5 power for 1 s. Give each test the floor its distance needs plus 3 ft.
4. **Lift Encoder Check. Nothing is powered, in Init or after play.** Keep `MAX_POWER` at 0.3. Put the lift on its bottom stop and init Lift Encoder Check. Init zeroes the encoder there. At Init the SDK gives every motor zero power, and `Lift` sets the lift motor to brake. So the lift resists your hand and sinks slowly when let go. This OpMode never powers the lift, and the Driver Station says so. This is the only step where hands touch the lift. Raise it slowly by hand about 10 in, measured with a tape. "height (in)" must go up and read about 10.
    - If the height goes down, `DIRECTION` is wrong. Press Stop, change it in `LiftConstants.java`, deploy, and do this step again.
    - If the height does not change, the encoder cable is not on the lift motor's port.
    - If the height goes up but not to about 10, `TICKS_PER_INCH` is wrong. Work it out again for your motor and spool.

    Lower the lift onto its stop, take your hands away, and press Stop before step 5.
5. **Lift Tuner, the small step. After play, the lift rises about 2 in.** Do this only after step 4 passed, with the lift on its stop. Init Lift Tuner. Nothing moves on Init. From now on keep hands off the lift. Press play: nothing moves, because the target is the bottom. Press dpad right once. The lift must rise about 2 in and hold there. Press dpad down and it returns to its stop.
    - If the lift presses down into its bottom stop instead, or the height drops below zero, press Stop. The motor and its encoder disagree: the motor's power wires are reversed, or its encoder cable is on another port. Fix the wiring. `DIRECTION` cannot fix this, because it flips the motor and the encoder together.
    - If a "Lift power cut" line shows, press Stop. See "Two lift power cuts".
6. **Lift Tuner, the full step. After play, the lift rises 20 in.** Do this only after step 5 passed. Press dpad up. The lift rises to `SCORE_IN`, 20 in, and holds. Press dpad down and it returns to its stop. Press dpad down before you stop the OpMode.
7. **Lift Tuner, raising the power cap. After play, the lift rises 20 in, faster at each step.** Raise `MAX_POWER` in steps, such as 0.5, then 0.7, then 1.0. Change it in `LiftConstants.java` and deploy. A Dashboard change is lost when the app restarts, and autonomous reads the file. Take each step only on the team's yes, after a run at the current cap rose the right way and stopped at 20 in and at the bottom. Then tune `kP`, `kD` and `kG`, and copy the values into the file. Last, time a full raise on the Dashboard graph and set `MOVE_TIMEOUT_MS` to about twice that.
8. **No OpMode. The claw servo moves.** With the claw's linkage free and fingers out of the claw, check that `OPEN_POSITION` and `CLOSED_POSITION` in `ClawConstants` open and close the claw without straining the servo. The repo has no claw tuner, so use a servo programmer or the REV Hardware Client.
9. **Blue TeleOp, on the stand. After play the wheels spin and the claw closes.** Put the robot on the stand, wheels off the ground, with the lift on its bottom stop. Init Blue TeleOp. Nothing moves on Init. The Driver Station says whether teleop kept the last pose or started fresh. Press BACK to start fresh. On play the claw servo moves to `CLOSED_POSITION`, and a raised lift goes down to its stop. Push the left stick forward, then left, and the right stick left. The wheels must spin to drive forward, strafe left and turn counterclockwise. Full stick gives half power. Do not press X or B in this step.
10. **Blue TeleOp, on the field. After play the robot drives. X raises the lift 20 in. B drives the robot by itself, possibly at full power.** Put the robot on blue's start pose with the lift on its bottom stop. Init and keep the robot still. Press BACK, and check that the Driver Station says it started fresh. On play the claw closes. Drive with the sticks. Full stick gives half power, set by `DRIVE_SCALE`. Raise it in steps toward 1.0 once the team has driven at the current one. Press X: the lift rises 20 in, the claw opens and closes, and the lift comes down.
    - Hold B only after step 3 is done. The robot then drives itself about 27 in to the score pose. Pedro Pathing has no power limit for holding a pose, and `DRIVE_SCALE` does not apply. From 27 in away, B drives at full power. Clear the path to the score pose first, and let go of B to stop.
11. **Blue Auto or Red Auto, first on the stand, then on a clear field. Nothing moves on Init. After play the robot drives and the lift rises 20 in.** Pick the alliance OpMode that matches your side. Blue's start pose is x 135 in, y 36 in, facing 180 degrees. Red's is the same pose turned half a turn about the field centre: x 9 in, y 108 in, facing 0 degrees. Paths run at `FIRST_RUN_PATH_SPEED`, 0.3 of the top speed.
    - **On the stand first.** Put the robot on the stand with the lift on its bottom stop, and init. The Driver Station says it started fresh, with the pose and the lift height. Nothing moves. Press play. The wheels turn at about a quarter of full power and keep turning. The score pose is 27 in straight ahead, so they must turn to drive the robot forward. The robot never gets there, so the routine stays on "drive to score". "routine done" stays false, and the lift never rises. Press Stop.
    - **Then on the floor.** Put the robot on the start pose with the lift on its bottom stop, and init. Init zeroes the lift. After play the robot drives about 27 in to the score pose, the lift rises 20 in, the claw opens and closes, and the lift comes down. Then the robot drives about 29 in to park and turns 90 degrees. Once this works, raise `FIRST_RUN_PATH_SPEED` in steps toward 1.0.
    - If the lift is still short of 20 in after `MOVE_TIMEOUT_MS`, 5 s, the raise times out. The lift goes back down without the claw opening, and the robot parks. Either the lift is slower than the timeout allows, or `kG` is too low to hold it within 0.5 in of 20 in. Check the battery, then see step 7.

## What is not proven yet

The unit tests run without a robot. Nothing here has run on a Control Hub. A team with a robot should check these first:

- The drive motor directions and Pinpoint pod directions in `pedro/Constants.java`. Its numbers are Pedro Pathing's documented example values, not values tuned on a robot. Run the tuners in `pedro/Tuning.java` before trusting a path.
- How Pedro Pathing's tuners start and stop. It comes from reading the code of the tuning library and the SDK. A robot run must show that a confirm on the web page starts the step, and that Driver Station Stop cuts the wheels in a Foresight step that has no Stop check of its own.
- The Foresight table's stopping distances and floor sizes. They are worked out from Pedro Pathing's example numbers.
- The stick signs in `MainTeleop.java`. They follow Pedro Pathing's `Mecanum` source, where positive strafe is left and positive turn is counterclockwise.
- The lift's direction, `TICKS_PER_INCH` and gains in `LiftConstants.java`, using Lift Encoder Check and Lift Tuner.
- The lift's speed. `MOVE_TIMEOUT_MS` assumes about 7.5 in/s at a `MAX_POWER` of 0.3. A slower lift times out every raise.
- Homing. The lift cannot find its own bottom stop. A zero taken with the lift off its stop gives a wrong height until the next zero. The real fix is homing: drive the lift down slowly at init until it stalls on its stop, then zero there. The repo does not do this yet.
- The stall cut's values. `STALL_IN` 0.25 in and `STALL_MS` 0.5 s are worked out for a `MAX_POWER` of 0.3. A lift that rises slower than 0.5 in/s at the cap would be cut by mistake.
- The first-run limits. `DRIVE_SCALE` 0.5 and `FIRST_RUN_PATH_SPEED` 0.3 have not been driven. On the stand, autonomous should turn the wheels at about a quarter of full power. That figure is worked out from the example numbers.
- Holding B in teleop makes the robot drive itself to the score pose at up to full power. It runs on Pedro Pathing's example gains until step 3 of the first run replaces them.
- The loop rate. Pedro Pathing reads the Pinpoint over I2C, which is not part of a bulk read.
- The hub check in `Handoff`. The SDK 12.0.0 bytecode shows that an OpMode gets the same hub objects as the last one in the same robot start, and new ones after Restart Robot. A robot run must confirm it. Run autonomous, then init teleop: it must say it kept the pose. Press Restart Robot and init teleop: it must say it started fresh. If the hub objects do not last between OpModes on a real robot, every teleop starts fresh and zeroes the lift where it is, so the lift must be on its stop.
- An Expansion Hub wired to a Control Hub over RS485. Restart Robot may not reset it, so its counts may survive. Teleop still starts fresh.
- A hub that loses power and resets during a match keeps its objects but loses its counts. `Handoff` cannot see that, and teleop would keep a wrong lift count.
- Whether the Pinpoint keeps its own position between OpModes. Teleop does not rely on it: it sets the saved pose. After autonomous, check that teleop's pose matches where the robot is.
- That the lift is unpowered and braked during Init. The SDK 12.0.0 bytecode shows every motor set to zero power and float at each init, and `Lift` then sets brake. How hard the brake resists a hand, and how fast the lift sinks, depends on the slide and has not been seen.
- The 500 ms wait at init and the IMU recalibration, read from Pedro Pathing 3.0.2's source. Whether the Pinpoint's heading drifts when the robot is bumped during it has not been seen.
- The 1 in margin outside the lift's travel. A lift that overshoots the top by more than that loses power, drops back, and gets power again.
- A build from a fresh clone. CubeLib comes from JitPack. The app has been built only from a computer that already had every library downloaded. Whether JitPack still serves `com.github.kleongf:Cubelib:7692281` to a new computer has not been checked.

## Licence

The project holds code under three licences.

- **The Kit's own files in `TeamCode`** are under the MIT licence in `TeamCode/LICENSE`, copyright 2026 FTC Agent Kit contributors.
- **`TeamCode/src/main/java/org/firstinspires/ftc/teamcode/pedro/procedures/` and `pedro/Tuning.java`** come from Pedro Pathing's quickstart, `github.com/Pedro-Pathing/Quickstart`. That repository is under BSD-3-Clause-Clear, the same FIRST licence text as `LICENSE`. These files keep that licence. The MIT licence does not cover them.
- **The rest of the project** is FIRST's FTC SDK, under FIRST's BSD-3-Clause-Clear licence in `LICENSE`, copyright 2014-2022 FIRST.

BSD-3-Clause-Clear grants no patent rights.
