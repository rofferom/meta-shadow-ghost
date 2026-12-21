SUMMARY = "Networking and SSH on the read-only Shadow Ghost image"
DESCRIPTION = "Configures ConnMan for Ethernet and the AP6356S Wi-Fi, with \
its state in /var/lib (persistent with shadow-ghost-persistence), and \
Dropbear for development access."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

COMPATIBLE_MACHINE = "^shadow-ghost$"
PACKAGE_ARCH = "${MACHINE_ARCH}"

inherit features_check
REQUIRED_DISTRO_FEATURES = "systemd"

SRC_URI = "file://connman-board.conf file://shadow-ghost.conf"
S = "${UNPACKDIR}"

do_install() {
    install -D -m 0644 ${S}/connman-board.conf ${D}${systemd_system_unitdir}/connman.service.d/shadow-ghost.conf
    install -D -m 0644 ${S}/shadow-ghost.conf ${D}${sysconfdir}/connman/shadow-ghost.conf
}

FILES:${PN} = " \
    ${systemd_system_unitdir}/connman.service.d/shadow-ghost.conf \
    ${sysconfdir}/connman/shadow-ghost.conf \
    "
CONFFILES:${PN} = "${sysconfdir}/connman/shadow-ghost.conf"

RDEPENDS:${PN} = " \
    busybox connman connman-client dbus dropbear shadow-ghost-persistence \
    kernel-module-brcmfmac kernel-module-brcmfmac-wcc \
    shadow-ghost-ap6356-firmware-wifi \
    "
