FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI:append:shadow-ghost = " file://0001-bluez-configure-board-bluetooth-pairing.patch"

# The sixaxis plugin pairs PlayStation pads by USB cable: the
# DualShock 3 can only be paired this way. Plugged in, the pad is given
# the adapter's address and trusted after the agent authorises it.
# BlueZ exempts cable-paired pads from ClassicBondedOnly, which stays on.
PACKAGECONFIG:append:shadow-ghost = " sixaxis"
