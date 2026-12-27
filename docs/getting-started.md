# Getting started with meta-sequoia

## Prerequisites
Docker, and `curl` if `kas-container` has to be downloaded. `bmaptool` for flashing.

## Build
`make build` is a no-op for this layer. For a full local image:

```bash
make image sequoia
```

## Run
Flash the built image to a device (replace `/dev/sdX`; this overwrites it):

```bash
make flash sequoia DEVICE=/dev/sdX
```

## Test
Not applicable: the Makefile has no test target and the repository has no tests.

## Troubleshooting
- `make swu` looks for a `core-image-full-cmdline` rootfs. The image recipes here are named `sequoia-image*`, so check the artifact name before relying on it.
