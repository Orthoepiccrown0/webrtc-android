#!/usr/bin/env python3
"""Prepare the reviewed version bump on main after a successful SDK release."""
import sys
from pathlib import Path

from release import ARTIFACTS, ROOT, parse_version, properties, stable_tags


def update(version):
    current = properties()["sdkVersion"]
    target, _ = parse_version(version)
    if target <= parse_version(current)[0]:
        print(f"main already uses {current}.")
        return

    # A retry of an older run must not propose a downgrade while a newer PR is open.
    for tag, parts in stable_tags("HEAD"):
        if parts > target:
            print(f"Skipping {version} because main already contains {tag}.")
            return

    render(version, ROOT)


def render(version, destination, docs_only=False):
    defaults = properties()
    current, group = defaults["sdkVersion"], defaults["sdkGroup"]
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
        if docs_only and not name.endswith(".md"):
            continue
        path = ROOT / name
        text = path.read_text(encoding="utf-8")
        for marker in markers:
            if marker not in text:
                raise ValueError(f"{name}: missing current SDK reference {marker!r}")
            text = text.replace(marker, marker.replace(current, version))
        changes[destination / name] = text
    for path, text in changes.items():
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text, encoding="utf-8")


if __name__ == "__main__":
    if sys.argv[1] == "--docs":
        render(sys.argv[2], Path(sys.argv[3]), docs_only=True)
    else:
        update(sys.argv[1])
