---
name: lift-power-safety
description: Checks that the lift motor gets power only when it should, for every order of loop inputs and every encoder count in range. The checks cover the MAX_POWER cap, the travel cut, the resting-on-bottom cut, and the stall cut and its latch. Use after any change to Lift, LiftMath, StallCut, CachedMotor or LiftConstants, before you copy lift code into a Team Repo, or when asked whether the lift's power cuts still hold.
---

# Lift power safety

## The promise

**Property.** The lift motor gets power only when it should. Four clauses hold after every loop of `Lift.periodic()`:

- **CAP.** Every power sent to the motor is within `MAX_POWER`, held between 0 and 1.
- **OFF.** When the height reads more than `LIMIT_MARGIN_IN` outside `BOTTOM_IN` to `TOP_IN`, the motor has no power and `cut()` says `OUTSIDE_TRAVEL`. When the target is the bottom and the lift is within `TOLERANCE_IN` of it, the motor has no power.
- **LATCH.** Once `cut()` says `STALLED`, the motor has no power and `cut()` is not `NONE` until the next `setTarget`.
- **STALL.** When every loop asks for the cap, the encoder count stays the same and no `setTarget` comes, then `STALL_MS` after the first of those loops the motor has no power and `cut()` says `STALLED`.

**Harm if it breaks.** The lift drives past the end of its slide, which has no top stop (`ROBOT.md`). Or it pushes a motor into a hard stop until something burns or strips, or it runs faster than the first-run cap a student trusts. Teams copy this code, so the bug spreads to their robots.

## How it is checked

The check is the JUnit class `TeamCode/src/test/java/org/firstinspires/ftc/teamcode/robot/subsystems/LiftPowerSafetyTest.java`. It drives the real `Lift`, `LiftMath`, `StallCut` and `CachedMotor` on a stand-in `DcMotorEx` and a stepped clock. It does not use a model of them. No model checker runs on this Android Java code, so the test enumerates inputs itself:

- `everyOrderOfLoopsKeepsThePowerPromise` is a breadth-first search over every sequence of loops, of any length. Each loop picks an optional `setTarget` (none, `BOTTOM_IN - 10`, `BOTTOM_IN`, `STEP_IN`, `SCORE_IN`, `TOP_IN + 10`). It also picks a clock gap of `STALL_MS / 2` or `STALL_MS - 1`. It also picks one of 13 encoder counts, one on each side of every edge: the travel margin at both ends, the bottom, `TOLERANCE_IN`, and `STALL_IN` from the middle. The search stops when no new state appears. The state is every field of `Lift` and of the repo classes it holds, read by reflection. A `long` field is a time stamp, kept as its age, and every age from `STALL_MS` on counts as one.
- `everyEncoderCountKeepsThePowerPromise` tries every encoder count from 10 in below the travel to 10 in above it, with each target. It starts from a new lift, from a lift pushing up at the cap, and from a lift already cut for a stall. Then it holds the count still past `STALL_MS`.

Both tests run under eight sets of Dashboard values: the file's own; `MAX_POWER` 1, 1.5, 0 and -0.5; `kG` 2; `kP` and `kG` with the wrong sign; and `kP` 50.

## Run it

From the repo root:

```sh
.claude/skills/lift-power-safety/check.sh
```

Arguments go on to Gradle, so `--offline` works. The run takes about 25 s cold, and the check itself about 11 s. A pass on commit `6a7dea2` prints:

```
lift-power-safety: 2 checks, 0 failed, 10.808 s
every count: 3764 counts, 542016 runs, stall due 529290, after a stall cut 275647
every order: 8 gains, 156 inputs per loop, 11319 states, 1765764 loops checked
  loops reading outside the travel 543312, resting on the bottom 150342, after a stall cut 165880, stall due 8888
```

The whole suite, `./gradlew :TeamCode:testDebugUnitTest`, runs it too.

## Read a failure

A failure names the clause, the Dashboard values, and the shortest list of loops that breaks it, in `Lift`'s words:

```
STALL: the lift was asked for the cap with the count at 1002 for 500 ms, but the motor has -0.3 and cut() is NONE
With the file's values (MAX_POWER 0.3, kP 0.15, kG 0.08, kD 0), from a new Lift with its target at BOTTOM_IN:
  1. clock +250 ms to 250, encoder reads 981 (11.993 in), periodic() -> motor power -0.3, cut() NONE
  2. clock +250 ms to 500, encoder reads 1002 (12.249 in), periodic() -> motor power -0.3, cut() NONE
  ...
```

Use the label to tell a real bug from a stale check:

- **CAP, OFF, LATCH or STALL** means a bug, unless the change meant to change the promise, for example a new kind of cut. If the change was meant, update the README section "Two lift power cuts" and the clause in `Run.step` together, in the same commit. Never weaken a clause only to make it pass.
- **MODEL** means the power `Lift` sent differs from `expectedPower`, which is `kP * (target - height) + kG`, capped, and 0 when outside the travel or resting. If the change to the controller was meant, such as a new feed-forward term, update `expectedPower`. Otherwise it is a bug. The STALL clause decides "asks for the cap" from `expectedPower`, so a stale `expectedPower` makes STALL wrong as well.
- **"no loop read outside the travel"** and the other "no loop" lines mean the inputs no longer reach that case, so the pass proved nothing. This happens when constants move the edges. Fix `edgeCounts`, `targets` or `loopGaps`.
- **A reflection error from `fields`** means `Lift` now holds an object the key cannot read. Teach `fields` to read it. Do not skip it unless it cannot change what the lift does next.

## When the code changes

Check whether a change touches the covered code. This shows committed and uncommitted changes since the sync commit:

```sh
git diff --stat 6a7dea2 -- TeamCode/src/main/java/org/firstinspires/ftc/teamcode/robot/subsystems/Lift.java TeamCode/src/main/java/org/firstinspires/ftc/teamcode/robot/logic/LiftMath.java TeamCode/src/main/java/org/firstinspires/ftc/teamcode/robot/logic/StallCut.java TeamCode/src/main/java/org/firstinspires/ftc/teamcode/lib/hardware/CachedMotor.java TeamCode/src/main/java/org/firstinspires/ftc/teamcode/robot/constants/LiftConstants.java build.dependencies.gradle
```

Any file listed means: run the check, then read the diff against the list below. The check can pass and still miss a change that adds a new input. Update the test when the change adds any of these:

- **A new input to the lift,** such as a limit switch, a current reading or a new public method. Add it to `Step` and to the search inputs.
- **A new time threshold.** `Run.age` caps ages at `STALL_MS`, so raise the cap above the new threshold.
- **A new `LiftConstants` value** that `periodic()` reads. Give it a value in `everyGains` or in `edgeCounts`.
- **A nonzero `kI`, or a `kD` that matters.** The test holds `kD` at 0 because CubeLib's `PIDController` times its derivative with `System.nanoTime`, which a test cannot step.

Move the sync commit below forward only after the check passes and you have confirmed that the coverage list still describes the code at the new commit. For a larger catch-up, use `/maintain-formal-verification-skill`.

## Coverage record

Last confirmed in step with the code at commit `6a7dea2`.

| File | Functions | Checked by |
|---|---|---|
| `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/robot/subsystems/Lift.java` | `Lift(DcMotorEx, LongSupplier)`, `setTarget`, `read`, `periodic`, `cut` | both tests |
| `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/robot/logic/LiftMath.java` | `ticksToInches`, `clampTarget`, `outsideTravel`, `restingOnBottom`, `power`, `atCap`, `cap` | both tests, through `Lift.periodic` |
| `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/robot/logic/StallCut.java` | `clear`, `update` | both tests. Orders of loops only in `everyOrderOfLoopsKeepsThePowerPromise` |
| `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/lib/hardware/CachedMotor.java` | `setPower`, `getCurrentPosition` | both tests, through `Lift.periodic` |
| `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/robot/constants/LiftConstants.java` | `TICKS_PER_INCH`, `kP`, `kG`, `MAX_POWER`, `POWER_WRITE_TOLERANCE`, `BOTTOM_IN`, `TOP_IN`, `SCORE_IN`, `STEP_IN`, `TOLERANCE_IN`, `LIMIT_MARGIN_IN`, `STALL_IN`, `STALL_MS` | read by both tests. `kD` is held at 0 |
| CubeLib `PIDController.calculate`, `io.github.kleongf:Cubelib:1.0.0-beta.3` | with `kI` and `kD` at 0 | MODEL |

## Not covered

- **Who calls the lift.** The check does not cover OpModes, `ScoreCommand` or `ExampleRobot`. It does not show that no OpMode powers the lift during Init: `MainTeleopTest`, `MainAutoTest` and `LiftTuningOpModesTest` test that with a few inputs.
- **`resetEncoder`.** It is never called between loops in the check.
- **`kD` other than 0, and Dashboard edits during a run.** Each run keeps one set of values. A cut in `MAX_POWER` smaller than `POWER_WRITE_TOLERANCE` during a run can leave the old power on the motor, because `CachedMotor` skips the write.
- **Edits to `TOP_IN`, `BOTTOM_IN`, `LIMIT_MARGIN_IN`, `STALL_IN`, `STALL_MS` or `TICKS_PER_INCH` from the Dashboard.** Only the file's values are checked.
- **A stall below the cap.** By design, `StallCut` watches only a power at the cap. With the file's gains, a lift jammed within about 1.5 in of its target asks for less than 0.3 and is never cut.
- **An encoder count that jitters while the lift is stalled.** STALL asks for a count that does not change. `StallCut` measures movement from the count where its watch began. A count that jitters inside `STALL_IN` can restart the watch once, which delays the cut past `STALL_MS`.
- **The robot.** The check runs on a computer, with a stand-in motor. It says nothing about the hub, the wiring or the encoder direction.
