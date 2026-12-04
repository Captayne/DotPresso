# Publication preparation

[Deutsch](../de/publication.md)

The public target is `Captayne/DotPresso/DotPresso-Connect/`. Only selected Connect
files belong there. Core is proprietary and its source must never be published.
The internal development Git history must never be pushed to the public repository.

`tools/export-source.py` reads staged/tracked paths inside Connect, accepts only
documented source roots and top-level publication files, excludes internal
reference tools, local configuration, private keys, test photos and Git metadata,
and rejects credential/private-key patterns. It creates a new/empty output folder
with a SHA-256 manifest. Review that exact manifest and snapshot before upload.
The generated manifest intentionally does not hash itself.

```sh
python tools/export-source.py --output .publication/release/DotPresso-Connect
```

The owner selected Apache-2.0 exclusively for Connect. Normal export requires
`LICENSE`; optional `--draft` remains available for local preparation.
Exporting is not publishing; this tool
makes no network requests and creates no remote branches or releases.

Place `tools/github-workflows/connect-ci.yml` at the public repository root's
`.github/workflows/connect-ci.yml`, alongside the Connect folder. GitHub does not
discover workflows nested inside that subfolder. The workflow builds Connect
only; it does not build, package or access private Core sources.

Use Connect-specific tags such as `connect-v0.3.1` and assets such as
`DotPresso-Connect-0.3.1.apk`, plus SHA-256 checksums. A Connect release must not
replace the Core release selected by GitHub's `/releases/latest` redirect. The
Core product's setup link follows that latest Core release page.

The currently built APK is a developer-signed debug build. If published as a
preview, identify that fact in its release notes. A production release requires
a deliberate signing-key and update policy; private signing keys never belong in
the source snapshot or release assets. Unit and link checks have run locally. The GitHub Actions page records the
separate CI result for the published source.
