SUMMARY = "Boot partition image for the Shadow Ghost"
DESCRIPTION = "FAT16 image for the boot-1 or boot-2 partition, holding the \
kernel Image and the device tree under the names the on-device U-Boot loads."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

COMPATIBLE_MACHINE = "^shadow-ghost$"
PACKAGE_ARCH = "${MACHINE_ARCH}"

inherit deploy nopackages

# Nothing is fetched or compiled: only the native FAT tools are needed.
INHIBIT_DEFAULT_DEPS = "1"
DEPENDS = "dosfstools-native mtools-native"
S = "${UNPACKDIR}"

# A boot partition is 229,376 sectors (112 MiB).
BOOTFS_SIZE_KB ?= "114688"
# FAT16, label "boot".
BOOTFS_LABEL ?= "boot"
# U-Boot loads /image (FAT is case-insensitive) and
# /shadow-ghost.dtb from the root of the partition.
BOOTFS_KERNEL_NAME ?= "Image"
BOOTFS_DTB_NAME ?= "shadow-ghost.dtb"

# The kernel deploys each DTB under the base name of its KERNEL_DEVICETREE
# entry. The boot partition holds exactly one.
BOOTFS_DTB_SOURCE ?= "${@' '.join(os.path.basename(f) for f in (d.getVar('KERNEL_DEVICETREE') or '').split())}"

do_deploy[depends] += "virtual/kernel:do_deploy"

# Extra files for the root of the partition, taken from DEPLOY_DIR_IMAGE,
# and the tasks that deploy them. Both are empty here; a layer on top sets
# them, for example from a .bbappend. Each entry of BOOTFS_EXTRA_FILES is
# "name" or "name;name-on-the-partition", as in IMAGE_BOOT_FILES.
BOOTFS_EXTRA_FILES ?= ""
BOOTFS_EXTRA_DEPENDS ?= ""
do_deploy[depends] += "${BOOTFS_EXTRA_DEPENDS}"

do_deploy() {
    set -- ${BOOTFS_DTB_SOURCE}
    if [ $# -ne 1 ]; then
        bbfatal "KERNEL_DEVICETREE must name exactly one device tree, not '${KERNEL_DEVICETREE}'"
    fi

    img=${B}/${PN}.vfat
    rm -f $img
    mkfs.vfat -F 16 -S 512 -n ${BOOTFS_LABEL} -C $img ${BOOTFS_SIZE_KB}
    mcopy -i $img ${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE} ::/${BOOTFS_KERNEL_NAME}
    mcopy -i $img ${DEPLOY_DIR_IMAGE}/$1 ::/${BOOTFS_DTB_NAME}
    # Quoted, so that the ";" of an entry stays data.
    extra="${BOOTFS_EXTRA_FILES}"
    for entry in $extra; do
        src=${entry%%;*}
        dst=${entry#*;}
        mcopy -i $img ${DEPLOY_DIR_IMAGE}/$src ::/$dst
    done
    mdir -i $img ::/

    install -m 0644 $img ${DEPLOYDIR}/${PN}-${MACHINE}.vfat
}
addtask deploy after do_compile before do_build
