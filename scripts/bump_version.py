#!/usr/bin/env python3
"""Bump base mod_version (preserving -<mc> / -neoforge-<mc> suffixes) across all 27 targets and versions/README.md."""
import argparse
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
VER_RE = re.compile(r"^\d+\.\d+\.\d+$")
PROP_RE = re.compile(r"(?m)^(mod_version\s*=\s*)(\d+\.\d+\.\d+)([^\r\n]*)")


def collect_props():
    props = [ROOT / "gradle.properties"]
    props.extend(sorted((ROOT / "versions").glob("*/*/gradle.properties")))
    return [p for p in props if p.is_file()]


def main():
    parser = argparse.ArgumentParser(description="Bump Trade Finder base mod_version everywhere.")
    parser.add_argument("version", nargs="?", help="New base version (e.g. 3.1.4)")
    parser.add_argument("--check", action="store_true", help="Verify all gradle.properties share one base version")
    args = parser.parse_args()

    props = collect_props()
    found = {}
    for p in props:
        txt = p.read_text(encoding="utf-8")
        m = PROP_RE.search(txt)
        if not m:
            print(f"ERROR: mod_version missing in {p}", file=sys.stderr)
            return 1
        found[p] = m.group(2).strip()

    unique = sorted(set(found.values()))
    if args.check:
        if len(unique) != 1:
            print(f"ERROR: Mismatched base versions found: {unique}", file=sys.stderr)
            for p, v in found.items():
                print(f"  {p.relative_to(ROOT)}: {v}", file=sys.stderr)
            return 1
        print(f"OK: all {len(props)} gradle.properties share base version {unique[0]}")
        return 0

    if not args.version or not VER_RE.match(args.version):
        print("Usage: bump_version.py <X.Y.Z> | --check", file=sys.stderr)
        return 1

    new_ver = args.version
    old_ver = unique[0] if len(unique) == 1 else None
    for p in props:
        txt = p.read_text(encoding="utf-8")
        new_txt = PROP_RE.sub(rf"\g<1>{new_ver}\g<3>", txt, count=1)
        if new_txt != txt:
            p.write_text(new_txt, encoding="utf-8")

    readme = ROOT / "versions" / "README.md"
    if readme.is_file() and old_ver:
        rtxt = readme.read_text(encoding="utf-8")
        if old_ver in rtxt:
            readme.write_text(rtxt.replace(old_ver, new_ver), encoding="utf-8")

    print(f"Bumped {len(props)} gradle.properties ({old_ver or 'mixed'} -> {new_ver}, suffixes preserved)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
