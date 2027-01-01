# Changelog

Notable changes to this repository, newest first.

## Unreleased

- **Security:** remove the default password of the `rpi` account. Set `SEQUOIA_SSH_AUTHORIZED_KEYS` or `SEQUOIA_USER_PASSWORD_HASH` before you build
- Add the proprietary license notice, contributing guide, security policy and this changelog.

## 2026-12-27

- Standardise README and add getting started guide and system diagram

## 2026-12-23

- Write the company name as SOCCENTRIC
- Switch license from MIT to AGPL-3.0, with a production license option

## 2026-12-06

- images: production and IV&V variants, following the Zion layout

## 2026-12-04

- build: make build is a no-op; full Yocto build moved to make image

## 2026-12-02

- build: make the Docker build the default make target

## 2026-12-01

- Initial public release of meta-sequoia
