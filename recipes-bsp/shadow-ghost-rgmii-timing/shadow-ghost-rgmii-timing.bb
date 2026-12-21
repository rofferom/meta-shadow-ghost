SUMMARY = "Ethernet RGMII delays per Shadow Ghost hardware revision"
DESCRIPTION = "Reads the product serial from vendor storage on the eMMC, \
read only, maps it to the hardware revision, records the revision in \
/run/shadow-ghost-hwrev and rewrites the GMAC RGMII delay fields for it \
before networking starts."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

COMPATIBLE_MACHINE = "^shadow-ghost$"
PACKAGE_ARCH = "${MACHINE_ARCH}"

inherit features_check systemd
REQUIRED_DISTRO_FEATURES = "systemd"

SRC_URI = "file://rgmii-timing file://shadow-ghost-rgmii-timing.service"
S = "${UNPACKDIR}"

do_install() {
    install -D -m 0755 ${S}/rgmii-timing ${D}${libexecdir}/shadow-ghost/rgmii-timing
    install -D -m 0644 ${S}/shadow-ghost-rgmii-timing.service ${D}${systemd_system_unitdir}/shadow-ghost-rgmii-timing.service
}

SYSTEMD_SERVICE:${PN} = "shadow-ghost-rgmii-timing.service"
FILES:${PN} = "${libexecdir}/shadow-ghost/rgmii-timing"

# devmem comes from our BusyBox fragment (recipes-core/busybox).
RDEPENDS:${PN} = "busybox"
