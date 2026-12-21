# Shadow Ghost kernel: linux-yocto 6.18 with the in-tree arm64 defconfig
# and the configuration fragments.
#
# There is no shadow-ghost BSP description in the yocto-kernel-cache, so
# the base configuration is the kernel's own arch/arm64/configs/defconfig
# (KBUILD_DEFCONFIG), expanded with alldefconfig. The fragments are then
# merged on top of it.

FILESEXTRAPATHS:prepend:shadow-ghost := "${THISDIR}/${PN}:"

COMPATIBLE_MACHINE:shadow-ghost = "shadow-ghost"
KMACHINE:shadow-ghost = "shadow-ghost"
KBUILD_DEFCONFIG:shadow-ghost = "defconfig"
KCONFIG_MODE:shadow-ghost = "alldefconfig"

SRC_URI:append:shadow-ghost = " \
    file://boot.cfg \
    file://compare.cfg \
    file://board.cfg \
    file://wireless.cfg \
    file://audio.cfg \
    file://video-decode.cfg \
    file://input.cfg \
    file://netfilter.cfg \
    file://slim-platforms.cfg \
    file://slim-drivers.cfg \
    file://slim-modules.cfg \
    file://containers.cfg \
    file://0001-ASoC-rt5651-give-the-codec-a-Kconfig-prompt.patch \
    file://0002-media-rkvdec-add-hevc-backend.patch \
    file://0003-media-rkvdec-validate-hevc-requests.patch \
    file://0004-mmc-core-clear-MQRQ_XFER_SINGLE_BLOCK-for-new-requests.patch \
    file://0005-drm-panfrost-expose-devfreq-load.patch \
    file://0006-drm-panfrost-complete-jobs-whose-interrupt-was-lost.patch \
    file://rk3399-shadow-ghost.dts \
    file://rk3399-shadow-ghost-emmc.dtsi \
    "

SHADOW_GHOST_GPU_PROFILING_FRAGMENTS:shadow-ghost = "${@bb.utils.contains('SHADOW_GHOST_GPU_PROFILING', '1', 'gpu-profiling.cfg', '', d)}"
SRC_URI:append:shadow-ghost = "${@' file://gpu-profiling.cfg' if d.getVar('SHADOW_GHOST_GPU_PROFILING_FRAGMENTS') else ''}"

# Keep the board device tree byte-exact
# in the layer and include board fixes in the staged kernel tree. Register
# the DTB in the arm64 kbuild Makefile.
SHADOW_GHOST_DTS = "rk3399-shadow-ghost.dts"
SHADOW_GHOST_EMMC_DTSI = "rk3399-shadow-ghost-emmc.dtsi"

do_patch:append:shadow-ghost() {
	dtsdir=${S}/arch/${ARCH}/boot/dts/rockchip
	dtb=$(basename ${SHADOW_GHOST_DTS} .dts).dtb
	install -m 0644 ${UNPACKDIR}/${SHADOW_GHOST_DTS} $dtsdir/${SHADOW_GHOST_DTS}
	install -m 0644 ${UNPACKDIR}/${SHADOW_GHOST_EMMC_DTSI} $dtsdir/${SHADOW_GHOST_EMMC_DTSI}
	printf '\n#include "%s"\n' "${SHADOW_GHOST_EMMC_DTSI}" >> "$dtsdir/${SHADOW_GHOST_DTS}"
	if ! grep -qx "dtb-\$(CONFIG_ARCH_ROCKCHIP) += $dtb" $dtsdir/Makefile; then
		echo "dtb-\$(CONFIG_ARCH_ROCKCHIP) += $dtb" >> $dtsdir/Makefile
	fi
}

# Fail the build if a value of our fragments did not reach the final
# .config: the system mounts its root without modules or initramfs, so a
# silently dropped =y is a board that does not boot. kernel-yocto's own
# audit (KCONF_AUDIT_LEVEL) cannot be limited to these fragments; at a
# strict level it also fails on the features linux-yocto adds for ptest.
SHADOW_GHOST_KERNEL_FRAGMENTS:shadow-ghost = "boot.cfg compare.cfg board.cfg wireless.cfg audio.cfg video-decode.cfg input.cfg netfilter.cfg slim-platforms.cfg slim-drivers.cfg slim-modules.cfg containers.cfg"
SHADOW_GHOST_KERNEL_FRAGMENTS:append:shadow-ghost = " ${SHADOW_GHOST_GPU_PROFILING_FRAGMENTS}"

python do_shadow_ghost_configcheck() {
    import re

    config = {}
    with open(os.path.join(d.getVar('B'), '.config')) as f:
        for line in f:
            m = re.match(r'^(CONFIG_\w+)=(.*)$', line.strip())
            if m:
                config[m.group(1)] = m.group(2)

    errors = []
    for name in d.getVar('SHADOW_GHOST_KERNEL_FRAGMENTS').split():
        path = os.path.join(d.getVar('UNPACKDIR'), name)
        with open(path) as f:
            for line in f:
                line = line.strip()
                m = re.match(r'^(CONFIG_\w+)=(.*)$', line)
                if m:
                    want = m.group(2)
                else:
                    m = re.match(r'^# (CONFIG_\w+) is not set$', line)
                    if not m:
                        continue
                    want = None
                got = config.get(m.group(1))
                if got != want:
                    errors.append('%s: %s requested %s, .config has %s'
                                  % (name, m.group(1), want or 'unset', got or 'unset'))
    if errors:
        bb.fatal('Kernel fragment values missing from .config:\n' + '\n'.join(errors))
    bb.note('All values of %s are in .config' % d.getVar('SHADOW_GHOST_KERNEL_FRAGMENTS'))
}
do_shadow_ghost_configcheck[dirs] = "${B}"

# linux-yocto's invalid-symbol audit reports CONFIG_SND_SOC_ROCKCHIP, a
# symbol that the 6.18 arm64 defconfig still sets but no Kconfig defines.
# The check above already fails on any of our own symbols that does not
# exist, since its requested value cannot reach .config.
KCONF_BSP_AUDIT_LEVEL:shadow-ghost = "0"

# Only for this machine, so that other machines' kernel tasks are unchanged.
python () {
    if d.getVar('SHADOW_GHOST_KERNEL_FRAGMENTS'):
        bb.build.addtask('do_shadow_ghost_configcheck', 'do_compile', 'do_kernel_configme', d)
}
