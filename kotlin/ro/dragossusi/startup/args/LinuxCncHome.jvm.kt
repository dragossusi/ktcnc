package ro.dragossusi.startup.args

import kotlinx.io.files.Path

val LinuxCncHome: Path = Path(
    checkNotNull(System.getenv("LINUXCNC_HOME")) {
        "LINUXCNC_HOME env not set"
    }
)
