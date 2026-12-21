FILESEXTRAPATHS:prepend:shadow-ghost := "${THISDIR}/${BPN}:"
SRC_URI:append:shadow-ghost = " file://uart2.conf;subdir=${BP}"

do_install:append:shadow-ghost() {
    # Set the baud rate explicitly when the bootloader sends console=/dev/null.
    install -D -m 0644 ${S}/uart2.conf \
        ${D}${sysconfdir}/systemd/system/serial-getty@ttyS2.service.d/uart2.conf
    sed -i -e 's|@AGETTY@|${base_sbindir}/agetty|g' \
        ${D}${sysconfdir}/systemd/system/serial-getty@ttyS2.service.d/uart2.conf
}
