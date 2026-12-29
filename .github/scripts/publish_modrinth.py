#!/usr/bin/env python3
import glob
import json
import os
import re
import sys
import urllib.error
import urllib.request
import uuid

API = "https://api.modrinth.com/v2"
USER_AGENT = "AnarchByte0/TradeFinder/release-publisher (https://github.com/AnarchByte0/TradeFinder)"

GAME_VERSIONS_MAP = {
    "1.16.5": ["1.16.5"],
    "1.17.1": ["1.17", "1.17.1"],
    "1.18.2": ["1.18.2"],
    "1.19.2": ["1.19", "1.19.1", "1.19.2"],
    "1.19.4": ["1.19.4"],
    "1.20.1": ["1.20", "1.20.1"],
    "1.20.4": ["1.20.3", "1.20.4"],
    "1.20.6": ["1.20.5", "1.20.6"],
    "1.21.1": ["1.21", "1.21.1"],
    "1.21.4": ["1.21.4", "1.21.5"],
    "1.21.8": ["1.21.6", "1.21.7", "1.21.8"],
    "1.21.11": ["1.21.11"],
    "26.1.2": ["26.1", "26.1.1", "26.1.2"],
    "26.2": ["26.2"],
    "26.3": ["26.3"],
    "26.4.1": ["26.4", "26.4.1"],
}

JAR_RE = re.compile(r"^tradefinder-(\d+\.\d+(?:\.\d+)?)\+mc(.+?)(-neoforge)?\.jar$")
LEGACY_JAR_RE = re.compile(r"^tradefinder-(\d+\.\d+(?:\.\d+)?)-(neoforge-)?(.+?)\.jar$")


def api_json(method, path, token, payload=None):
    data = None
    headers = {
        "User-Agent": USER_AGENT,
        "Authorization": token,
    }
    if payload is not None:
        data = json.dumps(payload).encode("utf-8")
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(API + path, data=data, headers=headers, method=method)
    with urllib.request.urlopen(req, timeout=60) as resp:
        raw = resp.read().decode("utf-8")
        return json.loads(raw) if raw else None


def upload_version(token, meta, jar_path):
    boundary = "----TradeFinderModrinth" + uuid.uuid4().hex
    parts = []

    def add_field(name, value):
        parts.append(f"--{boundary}\r\n".encode("utf-8"))
        parts.append(f'Content-Disposition: form-data; name="{name}"\r\n\r\n'.encode("utf-8"))
        parts.append(value.encode("utf-8"))
        parts.append(b"\r\n")

    add_field("data", json.dumps(meta))

    filename = os.path.basename(jar_path)
    with open(jar_path, "rb") as f:
        file_bytes = f.read()

    parts.append(f"--{boundary}\r\n".encode("utf-8"))
    parts.append(f'Content-Disposition: form-data; name="file"; filename="{filename}"\r\n'.encode("utf-8"))
    parts.append(b"Content-Type: application/java-archive\r\n\r\n")
    parts.append(file_bytes)
    parts.append(b"\r\n")
    parts.append(f"--{boundary}--\r\n".encode("utf-8"))

    body = b"".join(parts)
    headers = {
        "User-Agent": USER_AGENT,
        "Authorization": token,
        "Content-Type": f"multipart/form-data; boundary={boundary}",
        "Content-Length": str(len(body)),
    }
    req = urllib.request.Request(API + "/version", data=body, headers=headers, method="POST")
    with urllib.request.urlopen(req, timeout=120) as resp:
        return json.loads(resp.read().decode("utf-8"))


def main():
    token = os.environ.get("MODRINTH_TOKEN", "").strip()
    if not token:
        print("MODRINTH_TOKEN is not set; skipping Modrinth publish.")
        return 0

    project_id = os.environ.get("MODRINTH_PROJECT_ID", "VkTdhN8q").strip()
    dist_dir = os.environ.get("DIST_DIR", "dist").strip()
    readme_path = os.environ.get("README_PATH", "README.md").strip()
    release_tag = os.environ.get("RELEASE_TAG", "").strip()
    changelog_override = os.environ.get("RELEASE_CHANGELOG", "").strip()

    if readme_path and os.path.isfile(readme_path):
        with open(readme_path, "r", encoding="utf-8") as f:
            readme = f.read()
        readme = readme.replace(
            'src="common/src/main/resources/assets/librarian-trade-finder/icon.png"',
            'src="https://raw.githubusercontent.com/AnarchByte0/TradeFinder/main/common/src/main/resources/assets/librarian-trade-finder/icon.png"',
        )
        for rel in ("README.uk.md", "versions/README.md", "LICENSE"):
            readme = readme.replace(f"({rel})", f"(https://github.com/AnarchByte0/TradeFinder/blob/main/{rel})")
        print(f"Syncing Modrinth project body & summary from {readme_path} ({len(readme)} chars)...")
        api_json(
            "PATCH",
            f"/project/{project_id}",
            token,
            {
                "title": "Trade Finder",
                "body": readme,
                "description": "Client-side Fabric & NeoForge mod to find Librarian Villager trades with icon UI, presets, Auto-Buy, Auto-DC, tick delay & 16 languages.",
                "donation_urls": [
                    {"id": "ko-fi", "platform": "Ko-fi", "url": "https://ko-fi.com/anarchbyte"},
                    {"id": "bmac", "platform": "Buy Me a Coffee", "url": "https://buymeacoffee.com/anarchbyte"},
                ],
            },
        )

    existing = api_json("GET", f"/project/{project_id}/version", token) or []
    existing_numbers = {v.get("version_number") for v in existing}
    print(f"Found {len(existing_numbers)} existing version(s) on Modrinth.")

    jars = sorted(glob.glob(os.path.join(dist_dir, "tradefinder-*.jar")))
    jars = [j for j in jars if not j.endswith("-sources.jar")]
    if not jars:
        print(f"ERROR: No runnable tradefinder-*.jar found in {dist_dir}", file=sys.stderr)
        return 1

    uploaded = 0
    skipped = 0
    for jar_path in jars:
        filename = os.path.basename(jar_path)
        m = JAR_RE.match(filename)
        if m:
            mod_ver, mc_ver, loader_suffix = m.group(1), m.group(2), m.group(3)
            is_neoforge = bool(loader_suffix)
        else:
            lm = LEGACY_JAR_RE.match(filename)
            if not lm:
                print(f"Skipping unrecognized file: {filename}")
                continue
            mod_ver, loader_prefix, mc_ver = lm.group(1), lm.group(2), lm.group(3)
            is_neoforge = bool(loader_prefix)
        loader = "neoforge" if is_neoforge else "fabric"
        version_number = f"neoforge-{mc_ver}-{mod_ver}" if is_neoforge else f"{mc_ver}-{mod_ver}"
        legacy_number = f"{mod_ver}-neoforge-{mc_ver}" if is_neoforge else f"{mod_ver}-{mc_ver}"
        if version_number in existing_numbers or legacy_number in existing_numbers:
            print(f"SKIP (already published): {version_number}")
            skipped += 1
            continue

        game_versions = GAME_VERSIONS_MAP.get(mc_ver, [mc_ver])
        if changelog_override:
            changelog = changelog_override
        elif release_tag:
            changelog = f"Release {release_tag} ({loader.title()}) for Minecraft {mc_ver}.\n\nSee GitHub Release for details: https://github.com/AnarchByte0/TradeFinder/releases/tag/{release_tag}"
        else:
            changelog = f"Trade Finder {mc_ver}-{mod_ver} ({loader.title()})."

        deps = (
            []
            if is_neoforge
            else [
                {"project_id": "P7dR8mSH", "dependency_type": "required"},
                {"project_id": "mOgUt4GM", "dependency_type": "optional"},
            ]
        )
        display_name = (
            f"Trade Finder NeoForge {mc_ver}-{mod_ver}"
            if is_neoforge
            else f"Trade Finder {mc_ver}-{mod_ver}"
        )

        meta = {
            "project_id": project_id,
            "name": display_name,
            "version_number": version_number,
            "changelog": changelog,
            "dependencies": deps,
            "game_versions": game_versions,
            "version_type": "release",
            "loaders": [loader],
            "featured": True,
            "file_parts": ["file"],
            "primary_file": "file",
        }
        try:
            res = upload_version(token, meta, jar_path)
            print(f"OK: {version_number} -> {res.get('id')} ({','.join(game_versions)})")
            uploaded += 1
        except urllib.error.HTTPError as e:
            err_body = e.read().decode("utf-8", errors="replace")
            print(f"ERROR uploading {version_number}: HTTP {e.code} {err_body}", file=sys.stderr)
            return 1

    print(f"Done. Uploaded: {uploaded}, Skipped: {skipped}.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
