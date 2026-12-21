SUMMARY = "AP6356S Wi-Fi NVRAM and Bluetooth patchram for the Shadow Ghost"
DESCRIPTION = "Board files of the AP6356S module for the mainline brcmfmac \
and Broadcom serdev Bluetooth drivers, at the names they request for the \
shadow,ghost board. The generic Wi-Fi firmware comes from linux-firmware."
HOMEPAGE = "https://github.com/rofferom/rockchip-bsp"
LICENSE = "LICENSE.rockchip"
LIC_FILES_CHKSUM = "file://LICENSE.rockchip;md5=d63890e209bf038f44e708bbb13e4ed9"
NO_GENERIC_LICENSE[LICENSE.rockchip] = "LICENSE.rockchip"

COMPATIBLE_MACHINE = "^shadow-ghost$"
PACKAGE_ARCH = "${MACHINE_ARCH}"

# The public firmware files, fetched by commit and checked by SHA-256.
FIRMWARE_REV = "f4b13f7af66eaa023f942150fb3b1c6e79ddb90e"
FIRMWARE_BASE = "https://raw.githubusercontent.com/rofferom/rockchip-bsp/${FIRMWARE_REV}/firmware/broadcom/AP6356"
SRC_URI = " \
    ${FIRMWARE_BASE}/wifi/nvram_ap6356.txt;name=nvram;downloadfilename=nvram_ap6356-${FIRMWARE_REV}.txt \
    ${FIRMWARE_BASE}/bt/BCM4354A2.hcd;name=bluetooth;downloadfilename=BCM4354A2-${FIRMWARE_REV}.hcd \
    https://raw.githubusercontent.com/JeffyCN/meta-rockchip/a6c87af7c0/licenses/LICENSE.rockchip;name=license \
    "
SRC_URI[nvram.sha256sum] = "fa23dcba44074022314e9ac2eafb5993cf47f0a5b75df27f770f3e542f991560"
SRC_URI[bluetooth.sha256sum] = "f1daa6ab28699b72c8e47a34f43c095941c9aa542d0a5f4b55baebc5fd1aae99"
SRC_URI[license.sha256sum] = "2aad9af50e92c097c73848f457ed46ba38a52467b03b2ecd7bcbcb81db581ebe"

S = "${UNPACKDIR}"

do_install() {
    fw=${D}${nonarch_base_libdir}/firmware/brcm
    install -d $fw

    # brcmfmac asks for brcmfmac4356-sdio.<board>.{bin,txt}
    # first. The NVRAM is board-specific. The executable is the generic
    # linux-firmware file; the alias answers the board-specific request.
    install -m 0644 ${S}/nvram_ap6356-${FIRMWARE_REV}.txt $fw/brcmfmac4356-sdio.shadow,ghost.txt
    ln -s brcmfmac4356-sdio.bin $fw/brcmfmac4356-sdio.shadow,ghost.bin

    # btbcm reports the controller as BCM4356A2 and asks for
    # BCM4356A2.<board>.hcd, then BCM4356A2.hcd. Both get the AP6356S
    # patchram (a BCM4354A2 file).
    install -m 0644 ${S}/BCM4354A2-${FIRMWARE_REV}.hcd $fw/BCM4356A2.hcd
    ln -s BCM4356A2.hcd $fw/BCM4356A2.shadow,ghost.hcd
}

PACKAGES = "${PN}-wifi ${PN}-bluetooth"
FILES:${PN}-wifi = " \
    ${nonarch_base_libdir}/firmware/brcm/brcmfmac4356-sdio.shadow,ghost.txt \
    ${nonarch_base_libdir}/firmware/brcm/brcmfmac4356-sdio.shadow,ghost.bin \
    "
FILES:${PN}-bluetooth = "${nonarch_base_libdir}/firmware/brcm/BCM4356A2*.hcd"

# The kernel requires a signed regulatory database (CFG80211_REQUIRE_SIGNED_REGDB).
RDEPENDS:${PN}-wifi = "linux-firmware-bcm4356 wireless-regdb-static"
