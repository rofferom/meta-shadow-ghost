SUMMARY = "Persistent /var/lib on the read-only Shadow Ghost image"
DESCRIPTION = "Prepares the image for a persistent /var/lib. The boot \
medium names its own data partition on the kernel command line \
(systemd.mount-extra=...:/var/lib:...), so the partition is on the disk \
that holds the root. Without that argument, or if the mount fails, \
volatile-binds keeps /var/lib in RAM."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

COMPATIBLE_MACHINE = "^shadow-ghost$"
PACKAGE_ARCH = "${MACHINE_ARCH}"

inherit features_check
REQUIRED_DISTRO_FEATURES = "systemd"

S = "${UNPACKDIR}"

# Both files are a few lines, written here rather than shipped as files.
do_install() {
    # The RAM copy of /var/lib decides only after the data partition
    # mount was tried: it skips itself when /var/lib is already writable
    # (ConditionPathIsReadWrite=!/var/lib), and it is ordered before
    # local-fs.target, so every /var/lib user waits for both.
    install -d ${D}${systemd_system_unitdir}/var-volatile-lib.service.d
    printf '%s\n' \
        '[Unit]' \
        'After=var-lib.mount' \
        > ${D}${systemd_system_unitdir}/var-volatile-lib.service.d/shadow-ghost.conf

    # The data partition hides the image's /var/lib. The only file there
    # that matters is root's linger flag, which keeps root's user manager
    # (PipeWire, WirePlumber) running without a login.
    install -d ${D}${nonarch_libdir}/tmpfiles.d
    printf '%s\n' \
        'd /var/lib/systemd/linger 0755 root root -' \
        'f /var/lib/systemd/linger/root 0644 root root -' \
        > ${D}${nonarch_libdir}/tmpfiles.d/shadow-ghost-persistence.conf
}

FILES:${PN} = " \
    ${systemd_system_unitdir}/var-volatile-lib.service.d/shadow-ghost.conf \
    ${nonarch_libdir}/tmpfiles.d/shadow-ghost-persistence.conf \
    "

# systemd-makefs needs mkfs.ext4 to format sgdata on first boot.
RDEPENDS:${PN} = "volatile-binds e2fsprogs-mke2fs"
