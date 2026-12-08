# Robot Manifest

Confirmed facts about this robot that the code and the hub's
configuration can't show. Correct it by hand when the robot changes.

This file describes the Reference Repo's made-up example robot. A team
that starts from this repo deletes every entry below and records its own
robot.

## Robot

- Front: the claw side. (2026-12-07)
- Measurement origin: centre of the drivetrain, at floor level. (2026-12-07)

## Devices

### FRONT_LEFT_MOTOR

- Part: goBILDA 5203 Yellow Jacket, 312 RPM, 19.2:1. (2026-12-07)
- Drives: the front left mecanum wheel. (2026-12-07)
- Between: direct to a 104 mm goBILDA mecanum wheel. (2026-12-07)

### FRONT_RIGHT_MOTOR

- Part: goBILDA 5203 Yellow Jacket, 312 RPM, 19.2:1. (2026-12-07)
- Drives: the front right mecanum wheel. (2026-12-07)
- Between: direct to a 104 mm goBILDA mecanum wheel. (2026-12-07)

### BACK_LEFT_MOTOR

- Part: goBILDA 5203 Yellow Jacket, 312 RPM, 19.2:1. (2026-12-07)
- Drives: the back left mecanum wheel. (2026-12-07)
- Between: direct to a 104 mm goBILDA mecanum wheel. (2026-12-07)

### BACK_RIGHT_MOTOR

- Part: goBILDA 5203 Yellow Jacket, 312 RPM, 19.2:1. (2026-12-07)
- Drives: the back right mecanum wheel. (2026-12-07)
- Between: direct to a 104 mm goBILDA mecanum wheel. (2026-12-07)

### PINPOINT

- Part: goBILDA Pinpoint Odometry Computer, with two goBILDA 4-Bar Odometry Pods. (2026-12-07)
- Drives: nothing. It tracks the robot's position on the field. (2026-12-07)
- Direction: the forward pod counts up when the robot drives forward, and the strafe pod counts up when it strafes left. (2026-12-07)

### LIFT_MOTOR

- Part: goBILDA 5203 Yellow Jacket, 435 RPM, 13.7:1. (2026-12-07)
- Drives: a two-stage linear slide that raises the claw. (2026-12-07)
- Between: a string spool 38 mm in diameter. The slide is rigged continuous, so the claw rises as far as the string winds onto the spool. A hard stop at the bottom of travel. (2026-12-07)
- Travel: 24 in from the bottom stop to full height. (2026-12-07)
- Top stop: none. Only the code's `TOP_IN` keeps the lift from driving into the end of the slide. (2026-12-07)
- Direction: positive power raises the lift. (2026-12-07)

### CLAW_SERVO

- Part: goBILDA 2000 Series Dual Mode Servo, 25-2 torque. (2026-12-07)
- Drives: the claw's two fingers through a gear pair. (2026-12-07)

## Known problems

- `LIFT_MOTOR` encoder cable rubs on the first slide stage at full height. (2026-12-07)
