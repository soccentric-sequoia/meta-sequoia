# meta-sequoia

## Overview
meta-sequoia is the Yocto layer for Sequoia on Intel x86 (reference board LattePanda, series scarthgap). It provides the image recipes, A/B OTA with SWUpdate, first-boot setup and connectivity defaults, plus recipes for the Sequoia applications.

## How it fits
![How meta-sequoia fits in](docs/diagrams/system.drawio.svg)

Sequoia-OS includes this layer through kas. Its recipes build Sequoia-HAL, Sequoia-Client, Sequoia-Configuration and Sequoia-Instrumentation.

## Getting started
See [Getting started](docs/getting-started.md).
Background and earlier notes: [overview](docs/overview.md).

## License

Dual licensed: AGPL-3.0-only (see [LICENSE](LICENSE)), or a production license for closed-source products (contact info@soccentric.com). Third-party code keeps its own license.
