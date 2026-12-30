#!/usr/bin/env python3
"""Prepare the reviewed version bump on main after a successful SDK release."""
import sys

from release import ARTIFACTS, ROOT, parse_version, properties, stable_tags


def update(version):
    defaults = properties()
    current, group = defaults["sdkVersion"], defaults["sdkGroup"]
    target, _ = parse_version(version)
    if target <= parse_version(current)[0]:
        print(f"main already uses {current}.")
        return

    # A retry of an older run must not propose a downgrade while a newer PR is open.
    for tag, parts in stable_tags("HEAD"):
        if parts > target:
            print(f"Skipping {version} because main already contains {tag}.")
            return

    # Match only current installation references. Leave historical examples,
    # protocol versions and unrelated dependency coordinates alone.
    coordinates = [f"{group}:{artifact}:{current}`" for artifact in ARTIFACTS]
    references = {
        "gradle.properties": [f"sdkVersion={current}\n"],
        "showcase/gradle/libs.versions.toml": [f'directStream = "{current}"'],
        "README.md": [
            f"**Version:** `{current}`",
            f"/artifact/{group}/directstream/{current})",
            f'{group}:directstream:{current}"',
            f"| SDK {current} ",
            *coordinates,
        ],
        "docs/README.md": [f"Install SDK `{current}`", coordinates[0]],
        "docs/PUBLICATION.md": coordinates,
    }
    changes = {}
    for name, markers in references.items():
        path = ROOT / name
        text = path.read_text(encoding="utf-8")
        for marker in markers:
            if marker not in text:
                raise ValueError(f"{name}: missing current SDK reference {marker!r}")
            text = text.replace(marker, marker.replace(current, version))
        changes[path] = text
    for path, text in changes.items():
        path.write_text(text, encoding="utf-8")


if __name__ == "__main__":
    update(sys.argv[1])
