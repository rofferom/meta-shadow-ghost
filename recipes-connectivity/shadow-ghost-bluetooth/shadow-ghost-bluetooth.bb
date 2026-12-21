SUMMARY = "Bluetooth with BlueZ on the read-only Shadow Ghost image"
DESCRIPTION = "Keeps bluetoothd pairing state in /var/lib (persistent with \
shadow-ghost-persistence) and \
gives the controller its per-unit public address, the Wi-Fi MAC + 1, \
before bluetoothd starts. The kernel attaches the AP6356S controller and \
loads its patchram."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

COMPATIBLE_MACHINE = "^shadow-ghost$"
PACKAGE_ARCH = "${MACHINE_ARCH}"

inherit features_check
REQUIRED_DISTRO_FEATURES = "bluetooth systemd"

SRC_URI = " \
    file://bluetooth-board.conf \
    file://bt-address \
    file://shadow-ghost-bt-address@.service \
    file://80-shadow-ghost-bt-address.rules \
    "
S = "${UNPACKDIR}"

do_install() {
    install -D -m 0644 ${S}/bluetooth-board.conf ${D}${systemd_system_unitdir}/bluetooth.service.d/shadow-ghost.conf
    install -D -m 0755 ${S}/bt-address ${D}${libexecdir}/shadow-ghost/bt-address
    install -D -m 0644 ${S}/shadow-ghost-bt-address@.service ${D}${systemd_system_unitdir}/shadow-ghost-bt-address@.service
    install -D -m 0644 ${S}/80-shadow-ghost-bt-address.rules ${D}${nonarch_base_libdir}/udev/rules.d/80-shadow-ghost-bt-address.rules
}

FILES:${PN} = " \
    ${systemd_system_unitdir}/bluetooth.service.d/shadow-ghost.conf \
    ${systemd_system_unitdir}/shadow-ghost-bt-address@.service \
    ${libexecdir}/shadow-ghost/bt-address \
    ${nonarch_base_libdir}/udev/rules.d/80-shadow-ghost-bt-address.rules \
    "

# btmgmt (Set Public Address) is in bluez5-noinst-tools. bluetoothctl's
# mgmt menu has the same command, but it only runs commands once
# bluetoothd is on D-Bus, and the address must be set before that.
# bluetoothd opens ecb(aes) and cmac(aes) through AF_ALG to make its LE
# privacy key. On the RK3399 the built-in ARMv8 CE driver provides both
# (ecb-aes-ce, cmac-aes-ce). The generic cmac module is only a fallback,
# loaded by alias if that driver is configured out; no module depends
# pull it in.
RDEPENDS:${PN} = " \
    bluez5 bluez5-noinst-tools busybox shadow-ghost-network shadow-ghost-persistence \
    kernel-module-hci-uart kernel-module-rfcomm kernel-module-uhid \
    kernel-module-algif-skcipher kernel-module-algif-hash kernel-module-cmac \
    shadow-ghost-ap6356-firmware-bluetooth \
    "
