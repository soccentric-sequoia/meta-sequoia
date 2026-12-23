SUMMARY = "Sequoia OS production image"
DESCRIPTION = "Sequoia platform base with HAL, WebConfig and Instrumentation (where the board supports it). No validation client."
LICENSE = "AGPL-3.0-only"

SEQUOIA_VALIDATION_PACKAGES = ""

require recipes-core/images/sequoia-image.bb

IMAGE_INSTALL:append = " \
    sequoia-hal \
    webconfigd webconfig-static webconfig-schemas webconfig-manifest \
    instrumentation \
"
