# Contributing to meta-snapmakeru1

## Rules

- Every change comes by pull request against `main`, one topic each. Say what changes on the printer and what you tried: on a real printer, or which commands you ran.
- `kiln-os/` holds only the paths kiln-os lists for this repository, in `[repos.meta-snapmakeru1]` of its `tools/printer-repos.toml`. The list covers the printer's folders and files named for it, so a new file there needs nothing else. A file at another path is refused, and a new path needs a pull request in kiln-os first. No README goes into that folder.
- A new test is a file `kiln-os/tools/test_u1_*` with a line in `kiln-os/tools/tests.d/meta-snapmakeru1.list` of this repository (`FILE PRINTER`, the format of kiln-os's `tools/tests.list`). Don't add it to kiln-os's list.
- Pages for people go in `docs/`, not in `kiln-os/`. Link to a page of kiln-os with its full address.
- `docs/snapmakeru1/device.md` is made from `device.toml`. After a change there, in a kiln-os checkout: `buildroot/board/common/kiln_device.py page /path/to/device.toml > /path/to/meta-snapmakeru1/docs/snapmakeru1/device.md`.
- A change that people using the printer will notice has a line in `CHANGELOG.md`, in the same pull request and in plain words. It needs no line in kiln-os.
- No files from the printer's maker: no programs, libraries, kernel modules or firmware images. Firmware is built from source. Klipper firmware that Kiln built goes under `kiln-os/klipper/mcu-firmware/` with its `SHA256SUMS`.
- No passwords, tokens or keys, and no addresses of your own network: write `<printer-ip>` or `192.0.2.10` in examples.
- A change to the boot image or the boot picker (the paths in that file) needs a new date in `kiln-os/buildroot/board/snapmakeru1/boot-date`, in the same pull request: in a kiln-os checkout, `tools/boot_dates.py new buildroot/board/snapmakeru1/boot-date --tree /path/to/meta-snapmakeru1/kiln-os`. Printers see no update without it. kiln-os' tests fail while the files and the date don't fit.
- The layer rules are in kiln-yocto, `docs/printer-interface.md`: a printer layer uses only its own machine name and never changes a recipe other printers share.
- Patches in a layer carry an `Upstream-Status` line.
- Shared code is not changed here. Open that pull request in [kiln-os](https://github.com/kilnos-labs/kiln-os/blob/main/CONTRIBUTING.md) or [kiln-yocto](https://github.com/kilnos-labs/kiln-yocto).

## The check

`.github/workflows/check.yml` runs on every pull request, on GitHub's own runners, without secrets. It is kiln-yocto's `check/printer-repo.sh`, at the kiln-yocto commit named in that file:

- kas resolves `kas/snapmakeru1.yml` with your files in place of the pinned ones;
- `kiln-os/` has only allowed paths;
- no programs, archives, file system images or firmware other than Kiln's own; no file above 2 MiB;
- no tokens, private keys or password hashes; no private network address in the lines you added;
- shell scripts (shellcheck, errors only), Python, JSON, YAML, TOML and Klipper config files with their macros parse;
- `check/layer-scope.py --strict` on all layers.

It reads files. It does not build an image, and nothing runs on a printer. A pull request that passes is not a tested one.

To run it yourself you need docker, shellcheck and Python 3.11 or newer with PyYAML and Jinja2:

```sh
git clone https://github.com/kilnos-labs/kiln-yocto
git -C kiln-yocto checkout COMMIT        # the commit in .github/workflows/check.yml
kiln-yocto/check/printer-repo.sh meta-snapmakeru1 /path/to/meta-snapmakeru1 'snapmakeru1'
```

## Trying a change for real

- A build: kiln-yocto's README ("Building"). Builds for releases run on the release maintainer's machine only; a pull request never starts one.
- The files of `kiln-os/` in a kiln-os checkout: set this repository's `commit` in that checkout's `tools/printer-repos.toml` to your commit and run `tools/printer_repos.py overlay --repos DIR`, where DIR holds the clones of all printer repositories. It reads commits, not uncommitted files.

## After the merge

The next Kiln OS release moves its pin to the newest commit of `main` that builds and passes the release's tests. If your change has to wait for a change in kiln-os or kiln-yocto, say so in the pull request: the pin moves when both are there.
