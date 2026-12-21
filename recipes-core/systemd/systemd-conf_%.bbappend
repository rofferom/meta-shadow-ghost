# Hardware watchdog (the DesignWare WDT, built in).
# systemd keeps it fed every few seconds. If the kernel or PID 1 freezes,
# the board resets within 30 s. On a trial boot that reset counts as a
# failed try, so a slot that hangs is rolled back like one that panics
# (shadow-ab environment). A shutdown or reboot that hangs is
# reset after RebootWatchdogSec, systemd's default of 10 minutes.
#
# It does not cover a boot where PID 1 stays alive but never finishes
# (a unit that waits forever, or emergency mode): the watchdog is still
# fed then. Nor does it cover a hang before systemd starts, unless U-Boot
# left the watchdog running (WATCHDOG_HANDLE_BOOT_ENABLED). If 30 s is
# beyond the WDT's hardware maximum, the kernel's watchdog core pings it
# in between.
do_install:append:shadow-ghost() {
    printf '%s\n' '[Manager]' 'RuntimeWatchdogSec=30s' \
        > ${D}${systemd_unitdir}/system.conf.d/10-shadow-ghost-watchdog.conf
}
