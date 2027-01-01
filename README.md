# meta-sequoia

Yocto layer for Sequoia on Intel x86 (LattePanda).

Sequoia-OS adds this layer to its build to create flashable Linux images and update packages. The layer holds the image recipes, board changes, system services and update scripts. Most users should build through [Sequoia-OS](https://github.com/soccentric-sequoia/Sequoia-OS) and come here to change what goes into an image.

## Features

- Base, production and validation images
- Sequoia-HAL, WebConfig and Instrumentation in the production image
- GRUB configuration with an entry for each system slot
- SWUpdate scripts that switch between A/B slots by partition label
- Network setup with systemd-networkd and Wi-Fi

## Status

Known gaps:

- **`make swu` does not work.** It looks for a `core-image-full-cmdline` root filesystem, which the Sequoia images do not produce.
- **Update signing is not set up.** Set up SWUpdate signing before you use updates in a product.
- **No automatic rollback.** The boot check only records which slot started.
- **No results recorded.** No build, boot or update result for this layer on real hardware is recorded here. Treat images as development builds.
- **Builds are not reproducible.** The Sequoia-HAL, Sequoia-Client and WebConfig recipes follow the latest commit of their branch, so two builds can use different sources.
- **Raspberry Pi leftovers.** `rpi5-*` recipes and `wic/sdimage-rpi5.wks` come from another platform. The Sequoia images do not use them.

## Requirements

| Item | Value |
|---|---|
| Yocto series | `scarthgap` |
| Layers needed | `core`, `openembedded-layer`, `networking-layer`, `swupdate` |
| Yocto machine | `genericx86-64` |
| Layer priority | 10 |

The names are the ones in `conf/layer.conf`. Sequoia-OS fetches all of these layers for you.

## Quick start

You need a Linux host with Docker, GNU Make, Git and curl. A Yocto build can take 100 GB of disk space or more and some hours.

```bash
git clone https://github.com/soccentric-sequoia/Sequoia-OS.git
cd Sequoia-OS
make setup
make build sequoia
```

Find your card or disk with `lsblk`, then write the image to it. **This erases the device.**

```bash
make flash sequoia DEVICE=/dev/sdX
```

To work on the layer itself, clone it:

```bash
git clone https://github.com/soccentric-sequoia/meta-sequoia.git
```

Sequoia-OS checks the layer out to `meta/meta-sequoia`, as set in its `kas/repos/meta-sequoia.yaml`. That file follows `master`.

## Images

| Image | Use |
|---|---|
| `sequoia-image` | Base system with Sequoia-HAL and Sequoia-Client; the other images build on it |
| `sequoia-image-production` | For products: Sequoia-HAL and WebConfig, without Sequoia-Client |
| `sequoia-image-ivv` | Production plus Sequoia-Client, for verification and validation |

Sequoia-OS builds the production and validation images by default.

### Logging in

The image has one login account, `rpi`. It has no password, so nobody can log in until you add an SSH key or a password. Do this before you build, in `kas/boards/sequoia.yaml` of Sequoia-OS, by adding to its `local_conf_header`:

```yaml
local_conf_header:
  login: |
    SEQUOIA_SSH_AUTHORIZED_KEYS = "ssh-ed25519 AAAA... you@example.com"
```

To set a password instead, set `SEQUOIA_USER_PASSWORD_HASH` to the output of `openssl passwd -6`. Do not commit the hash. Updates replace these settings, so build every update with them too, or you lose access. Keys in `/home/rpi/.ssh/authorized_keys` are kept.

### Disk layout

- `wic/sequoia-intel.wks`: selected by the image recipe; disk `sda`

| Label | Size | Purpose |
|---|---|---|
| `boot` | 256 MiB | EFI boot partition |
| `rootfs-a` | 8 GiB | System slot A |
| `rootfs-b` | 8 GiB | System slot B |
| `home` | 1 GiB | User data, kept by updates |

## Updates

1. `pre-install.sh` finds the inactive slot by its label.
2. SWUpdate writes the new system to that slot.
3. `post-install.sh` changes `root=LABEL=` in the boot configuration to the new slot.
4. After the reboot, the boot check records the running slot.

There is no way back to the old slot without changing the boot entry by hand.

## Configuration

Set these in the kas configuration or `local.conf`:

| Variable | Default | Purpose |
|---|---|---|
| `SEQUOIA_SSH_AUTHORIZED_KEYS` | empty | SSH public keys for the `rpi` account; separate several with `\n` |
| `SEQUOIA_USER_PASSWORD_HASH` | `*` (no password) | Password hash for the `rpi` account |
| `SEQUOIA_DEV_BUILD` | off | `1` takes the latest Instrumentation commit |

WebConfig listens on port 8443 and, without encryption, on port 80. Change this in `recipes-apps/webconfig/files/webconfigd.env`.

Wi-Fi is not configured by default. Add your network in `recipes-connectivity/sequoia-connectivity/files/wpa_supplicant-wlan0.conf`.

## Commands

These run in this repository:

| Command | Purpose |
|---|---|
| `make help` | List the targets |
| `make image sequoia` | Build `sequoia-image` in Docker |
| `make sdk sequoia` | Build the SDK installer |
| `make esdk sequoia` | Build the extensible SDK installer |
| `make shell sequoia` | Open a shell in the build container |
| `make flash sequoia DEVICE=/dev/sdX` | Write the image; erases the device |
| `make clean` | Delete `build/` |
| `make clean-all` | Also delete downloads and the build cache |
| `make ci` | Run `bootstrap.sh`, which runs the stages in `.basecamp.yml` |

`make build`, `make setup`, `make test` and `make lint` only print a message.

The local build is a second way to build, separate from Sequoia-OS. `make image` builds `sequoia-image`, but the SDK targets use `core-image-full-cmdline` unless you add `IMAGE_TARGET=sequoia-image`.

## Testing

This layer has no automated tests. Build an image in Sequoia-OS, then check boot, login, network, update and rollback on your board.

## Repository layout

| Path | Contents |
|---|---|
| `conf/` | Layer configuration |
| `kas/` | Board and source configuration for the local build |
| `docker/` | Build container and SDK image files |
| `feature/` | Notes on the general build template |
| `recipes-apps/` | WebConfig and application recipes |
| `recipes-bsp/` | Board support, HAL and client recipes |
| `recipes-connectivity/` | Network setup |
| `recipes-core/` | Images, package groups and system services |
| `recipes-support/` | Support libraries |
| `recipes-swupdate/` | Update configuration and boot checks for the device |
| `scripts/` | Helper scripts |
| `swupdate/` | Update package description and install scripts |
| `wic/` | Disk layouts |
| `docs/` | Overview, getting started, system diagram |

## How it fits

![How meta-sequoia fits in](docs/diagrams/system.drawio.svg)

Sequoia-OS includes this layer through kas. Its recipes build Sequoia-HAL, Sequoia-Client, Sequoia-Configuration and Sequoia-Instrumentation.

## Documentation

- [Overview](docs/overview.md)
- [Getting started](docs/getting-started.md)
- [Changelog](CHANGELOG.md)

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Report security problems as described in [SECURITY.md](SECURITY.md).

## License

Dual licensed: AGPL-3.0-only ([LICENSE](LICENSE)) or a [proprietary license](LICENSE-PROPRIETARY.md). Third-party code keeps its own license.
