# BusyBox devmem: the register tool for the RGMII delay rewrite
# and for reading GRF_SOC_CON6 in the runtime capture. It maps
# the page of /dev/mem; read() and write() on /dev/mem fail with EFAULT
# for the GRF on this kernel.
FILESEXTRAPATHS:prepend:shadow-ghost := "${THISDIR}/${BPN}:"
SRC_URI:append:shadow-ghost = " file://devmem.cfg"

# The applet set differs from other machines of the same tune.
PACKAGE_ARCH:shadow-ghost = "${MACHINE_ARCH}"
