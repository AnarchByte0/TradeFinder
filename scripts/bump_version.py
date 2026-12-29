#!/usr/bin/env python3
"""Bump Trade Finder single-source mod_version in root gradle.properties and versions/README.md."""
import argparse
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
VER_RE = re.compile(r"^\d+\.\d+\.\d+$")
PROP_RE = re.compile(r"(?m)^(mod_version\s*=\s*)([^\r\n]+)")


def main():
    parser = argparse.ArgumentParser(description="Bump Trade Finder mod_version (single source of truth).")
    parser.add_argument("version", nargs="?", help="New version (e.g. 3.2.1)")
    parser.add_argument("--check", action="store_true", help="Verify root mod_version and no stray overrides exist")
    args = parser.parse_args()

    root_props = ROOT / "gradle.properties"
    txt = root_props.read_text(encoding="utf-8")
    m = PROP_RE.search(txt)
    if not m:
        print(f"ERROR: mod_version missing in {root_props}", file=sys.stderr)
        return 1
    current = m.group(2).strip()

    stray = []
    for p in sorted((ROOT / "versions").glob("*/*/gradle.properties")):
        ptxt = p.read_text(encoding="utf-8")
        if PROP_RE.search(ptxt):
            stray.append(str(p.relative_to(ROOT)))

    if args.check:
        if not VER_RE.match(current):
            print(f"ERROR: root mod_version '{current}' is not bare X.Y.Z", file=sys.stderr)
            return 1
        if stray:
            print(f"ERROR: stray mod_version overrides found in: {stray}", file=sys.stderr)
            return 1
        print(f"OK: mod_version is {current} (single source of truth, 0 overrides)")
        return 0

    if not args.version or not VER_RE.match(args.version):
        print("Usage: bump_version.py <X.Y.Z> | --check", file=sys.stderr)
        return 1

    new_ver = args.version
    new_txt = PROP_RE.sub(rf"\g<1>{new_ver}", txt, count=1)
    root_props.write_text(new_txt, encoding="utf-8")

    readme = ROOT / "versions" / "README.md"
    if readme.is_file() and current in readme.read_text(encoding="utf-8"):
        readme.write_text(readme.read_text(encoding="utf-8").replace(current, new_ver), encoding="utf-8")

    print(f"Bumped mod_version: {current} -> {new_ver}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
