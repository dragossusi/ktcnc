# Kotlin CNC

> [!IMPORTANT] 
> This is not an officially supported Google product

## About

I own a **Weiler E30** Lathe, built in 1993, that originally had a Sinumerik 805 controller, with some Weiler flavors on
top of it.
The Weiler's UI was enhancing the usage of the lathe with a few predefined called Simple Cycles, for operations like:
cutting tapers, radii, thread reliefs, among the default cycles for ID/OD turning, threading or drilling.
The HMI of that controller was a membrane keyboard and a 640x480 display.

The purpose of this project is to create a modern, touch screen based solution, for operating this lathe.
The display used is a Iiyama ProLite TF1215MC-B1 12" with a resolution of 1024x768px.
At least for now, the UI is made for this resolution. On higher resolutions it will scale, on smaller resolutions,
it might not fit.

Due to the environment in which this application will run, it was designed to be used without a mouse or keyboard that
can collect metal chips or coolant.
All the numeric inputs will be done from the touch screen.

The controller relies on two sources of inputs.

1. The touch screen (that emulates a mouse pointer input)
2. The physical buttons & handwheels on the apron of the machine and the spindle switch lever.

In order to maintain the UI cleanliness & logic, the UI does not contain actions for the physical buttons that are
present on the machine:
These include: E-Stop, Enable, Cycle Start, Cycle Stop, Spindle FWD/REV/STOP, Feed Override, Spindle Override, Joystick
functions for jogging or feeding.
The software will take all these physical inputs into account, but they are displayed in a read-only manner.

## Dependencies

This project depends on a 3rd party library, that handles the communication with LinuxCnc
library: https://github.com/dragossusi/ktlcnc

Follow the instructions there to build the library that this project depends on.

## Hal Pins

In order to have this software interact with the physical world (button presses, relays), this application relies on
some custom defined input/output hal pins.
Because these pins are defined in the software, the software need to run before they become available.
Therefore, these pins can be used only in postgui_hal files, because those files are executed after the UI was created.

The list of hal pins defined by this app is listed below. The names are quite self-explanatory, so only a few are
detailed

| Pin Name                           | Type  | Dir | Function                                                                            |
|------------------------------------|-------|-----|-------------------------------------------------------------------------------------|
| `weiler-e30.joystick-x-minus`      | BIT   | IN  |                                                                                     |
| `weiler-e30.joystick-x-plus`       | BIT   | IN  |
| `weiler-e30.joystick-z-minus`      | BIT   | IN  |
| `weiler-e30.joystick-z-plus`       | BIT   | IN  |
| `weiler-e30.joystick-rapid`        | BIT   | IN  |
| `weiler-e30.is-power-feeding`      | BIT   | OUT | In order to obtain power-feeding, there is some black magic done in classic ladder. |
| `weiler-e30.cycle-start`           | BIT   | IN  |
| `weiler-e30.cycle-stop`            | BIT   | IN  |
| `weiler-e30.spindle.switch-rev-in` | BIT   | IN  |
| `weiler-e30.spindle.switch-fwd-in` | BIT   | IN  |
| `weiler-e30.spindle.started`       | BIT   | OUT | With the original simodrive 611, this tells the contactors to enable the spindle    |
| `weiler-e30.spindle.actual-rpm`    | FLOAT | IN  |
| `weiler-e30.jog-increment-value`   | FLOAT | IN  |
| `weiler-e30.tool-change.number`    | S32   | IN  | This makes our app aware of tool changes requests                                   |
| `weiler-e30.tool-change.change`    | BIT   | IN  |
| `weiler-e30.tool-change.changed`   | BIT   | OUT |
| `weiler-e30.axis-limits.x-min`     | FLOAT | OUT | Used for virtual Limits                                                             |
| `weiler-e30.axis-limits.x-max`     | FLOAT | OUT | Used for virtual Limits                                                             |
| `weiler-e30.axis-limits.z-min`     | FLOAT | OUT | Used for virtual Limits                                                             |
| `weiler-e30.axis-limits.z-max`     | FLOAT | OUT | Used for virtual Limits                                                             |

## Build

This project uses [Bazel](https://bazel.build/) (via Bazelisk).

Optionally create a `user.bazelrc` file in the workspace root if you need local environment overrides (e.g., `ANDROID_HOME`):

```bazelrc
common --repo_env=ANDROID_HOME=/path/to/sdk
```

Build all targets:

```shell
bazel build //...
```

Run all tests:

```shell
bazel test //...
```

## Run the app

At least while in the development phase, in order to run the app locally, you will need to have LinuxCNC running in the
background.
This is because this app uses the same NML channels and reads the memory buffers that LinuxCNC is using to
interact with the UI.
That means that any `postgui.hal` files will have to be executed manually.

Run the desktop app using Bazel (specify an `.ini` file as an argument):

```shell
bazel run //kotlin/ro/dragossusi/frontend/app -- configs/sim/axis/lathe.ini
```

Run the backend RPC server:

```shell
bazel run //kotlin/ro/dragossusi/backend/server
```

Other arguments:

| command | description                |
|---------|----------------------------|
| tb      | disable system top app bar |

## Usage

TODO

## Screenshots

![InputDialogView.png](kotlin/ro/dragossusi/frontend/numpad/preview/InputDialogView.png)

[![screenshot](preview/programs.png)](preview/programs.png)

[![screenshot](preview/simple_cycles.png)](preview/simple_cycles.png)

[![screenshot](preview/status.png)](preview/status.png)

[![screenshot](preview/tools_holders.png)](preview/tools_holders.png)

[![screenshot](preview/turning_settings.png)](preview/turning_settings.png)
