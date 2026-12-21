# meta-shadow-ghost

Yocto BSP layer for the **Shadow Ghost** (Rockchip RK3399), machine
`shadow-ghost`, for Yocto 6.0 "Wrynose". Collection name `shadow-ghost-bsp`.

This layer provides board support only: the kernel, device tree and boot
partition, the Panfrost GPU and hardware video decoder drivers, and opt-in
packages for networking, Bluetooth and persistent state. Built alone, it gives
a console image. The Wayland desktop, launcher, emulator frontend, streaming
client, installer and update scheme are not here — they are assembled by a
separate integration project that adds this layer plus a product layer of its
own.

## What it provides

| Area | Content |
|---|---|
| Machine | `conf/machine/shadow-ghost.conf`: RK3399 tune, Panfrost GPU, squashfs root, serial console on `ttyS2` at 1,500,000 baud, game-pad and netfilter kernel modules |
| Kernel | `linux-yocto` 6.18 `.bbappend` with the board device tree and configuration fragments (audio, board, boot, input, netfilter, video decode, wireless, …) |
| Boot | `shadow-ghost-bootfs` (FAT boot partition with the kernel `Image` and DTB, plus any files a layer on top lists in `BOOTFS_EXTRA_FILES`), `shadow-ghost-fw-env` (`fw_printenv`/`fw_setenv` configuration) |
| Connectivity | `shadow-ghost-network` (ConnMan for Ethernet and Wi-Fi, Dropbear), `shadow-ghost-bluetooth` (`bluez5` tuning, board address step), `shadow-ghost-rgmii-timing` (Ethernet RGMII delays per hardware revision) |
| Core | `shadow-ghost-persistence` (`/var/lib` on a data partition when the boot medium names one, in RAM otherwise) |
| Firmware | AP6356S Wi-Fi/Bluetooth NVRAM and patchram at their mainline names |

## Dependencies

`openembedded-core` (`core`), branch `wrynose`.

## Use

Add the layer to `bblayers.conf` and build for the machine:

```sh
bitbake-layers add-layer /path/to/meta-shadow-ghost
MACHINE=shadow-ghost bitbake core-image-minimal
```

The build also needs `meta-poky` (or another distro) and the usual
OpenEmbedded layers in `bblayers.conf`, as for any BSP.

The machine installs only the kernel, its modules and the U-Boot environment
tools. The board packages need systemd, and the RGMII timing step is installed
only with it, so set in `local.conf`:

```
INIT_MANAGER = "systemd"
```

Networking, Bluetooth and persistent state are opt-in. They are written for the
machine's read-only squashfs root, keeping their state in `/var/lib`.
`shadow-ghost-bluetooth` pulls in the other two:

```
CORE_IMAGE_EXTRA_INSTALL += "shadow-ghost-network shadow-ghost-bluetooth"
```

## License

The metadata in this layer is MIT; see [`COPYING.MIT`](COPYING.MIT). Individual
recipes carry their own `LICENSE` for the software they ship (for example the
Wi-Fi and Bluetooth firmware), and the kernel patches are GPL-2.0.

## Contributing

Patches by pull request. Keep one logical change per commit, and prefer
`.bbappend` files and configuration fragments over forking upstream recipes.
