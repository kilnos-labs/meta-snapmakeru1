# meta-snapmakeru1

> **Not used by the build yet.** Until the switch is done, please keep sending pull requests to [kiln-os](https://github.com/kilnos-labs/kiln-os). The text below describes how it works after the switch. The automatic check for pull requests comes with it too.

[Kiln OS](https://github.com/kilnos-labs/kiln-os) for the Snapmaker U1: everything that only this printer needs, in one place.

## What is here

- `meta-snapmakeru1/`: the printer's Yocto layer: machine, images, kernel, boot files and its boards' firmware.
- `meta-kiln-rk3562/`: its processor, the Rockchip RK3562.
- `kiln-os/`: the printer's own Kiln OS files (Klipper settings, board files, patches), at the paths they have in kiln-os: `kiln-os/klipper/snapmakeru1/` is `klipper/snapmakeru1/` there. For example `kiln-os/buildroot/board/snapmakeru1/`, `kiln-os/buildroot/patches/snapmakeru1/`, `kiln-os/buildroot/platform/rk3562/`, `kiln-os/buildroot/package/snapmakeru1-system/`.
- `docs/snapmakeru1/`: the printer's pages for users and developers. Release pages and install kits link to them here. kiln-os keeps a short page with a link at each old place.
- `CHANGELOG.md`: what people using the printer will notice. Its new lines go into the release notes.
- `kas/`: the kas file from the time the layer was a folder of kiln-yocto. The one a build uses is `kas/snapmakeru1.yml` in [kiln-yocto](https://github.com/kilnos-labs/kiln-yocto).

Not here:

- Kiln OS itself (Klipper and Moonraker parts, the screen, plugins, tools every printer uses): [kiln-os](https://github.com/kilnos-labs/kiln-os).
- The build's shared part (`meta-kiln`, the kas files, the release tools): [kiln-yocto](https://github.com/kilnos-labs/kiln-yocto).

## Changing something

Open a pull request against `main`. A check reads the changed files (it builds nothing), and [DIEHARDave](https://github.com/DIEHARDave) merges it. [CONTRIBUTING.md](CONTRIBUTING.md) has the rules and how to run the check yourself.

A change to code that other printers use too is a pull request in kiln-os (or in kiln-yocto for `meta-kiln`), not here.

## How a change gets into a release

A Kiln OS release uses one commit of this repository. That commit is named in kiln-os (`tools/printer-repos.toml`) and in kiln-yocto (`kas/printers.yml`). A merge here changes no release by itself: the next release moves the pin to a newer commit of `main`, builds all printers together and tests them. It goes to testers first as a test release, then into a stable release.

Releases are published in kiln-os only. Printers look for updates there.

## Problems and ideas

A problem with the Snapmaker U1: [open an issue here](https://github.com/kilnos-labs/meta-snapmakeru1/issues/new/choose). A problem that other printers have too, or with a plugin: [kiln-os](https://github.com/kilnos-labs/kiln-os/issues). Questions: the [Kiln OS Discord](https://discord.gg/nyAj7VY9Eh).

## Maintainers

[DIEHARDave](https://github.com/DIEHARDave) (`.github/CODEOWNERS`). Releases: [djvalic](https://github.com/djvalic).

## Licence

GPL-3.0-or-later, see `LICENSE`. Files in `kiln-os/` keep their own licences: kernel and U-Boot files are GPL-2.0, patches to other projects have that project's licence.
