SUMMARY = "U-Boot environment location for the Shadow Ghost"
DESCRIPTION = "fw_env.config for fw_printenv and fw_setenv (libubootenv), \
pointing at the on-device U-Boot environment on the eMMC."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

COMPATIBLE_MACHINE = "^shadow-ghost$"
PACKAGE_ARCH = "${MACHINE_ARCH}"

SRC_URI = "file://fw_env.config"
S = "${UNPACKDIR}"

do_install() {
    install -D -m 0644 ${S}/fw_env.config ${D}${sysconfdir}/fw_env.config
}

FILES:${PN} = "${sysconfdir}/fw_env.config"
CONFFILES:${PN} = "${sysconfdir}/fw_env.config"

# fw_printenv and fw_setenv.
RDEPENDS:${PN} = "libubootenv-bin"
