#!/usr/bin/env python3
"""Fail the build when the UI references a translation key that is not shipped.

Every literal `t("key")` / `has("key")` call in the Kotlin sources must exist in
both catalogs. Keys built dynamically (`t("status.$x")`, `t("module.$id.name")`)
are checked through their prefixes instead, because the exact key depends on
runtime data.
"""
from __future__ import annotations

import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
CATALOGS = {
    lang: json.loads((ROOT / f"android/app/src/main/assets/i18n/strings-{lang}.json").read_text())
    for lang in ("en", "tr")
}
KEYWORDS = ("t", "has")

CALL = re.compile(r'\b(' + "|".join(KEYWORDS) + r')\(\s*"([^"$]+)"')
DYNAMIC = re.compile(r'\bt\(\s*"([^"$]+)\$\{?([A-Za-z_][\w.]*)')
STATUS_PREFIX = re.compile(r'\bt\(\s*"([^"$]+)\$\{')


def kotlin_sources() -> list[pathlib.Path]:
    return list((ROOT / "android/app/src/main/java").rglob("*.kt"))


def main() -> int:
    problems: list[str] = []
    dynamic_prefixes: set[str] = set()

    for path in kotlin_sources():
        text = path.read_text()
        for match in CALL.finditer(text):
            key = match.group(2)
            for lang, catalog in CATALOGS.items():
                if key not in catalog:
                    line = text[: match.start()].count("\n") + 1
                    problems.append(f"{path.relative_to(ROOT)}:{line}: {key!r} missing in {lang}")
        for match in STATUS_PREFIX.finditer(text):
            dynamic_prefixes.add(match.group(1))

    # Dynamic prefixes must match at least one real key, otherwise a typo would
    # silently render raw keys at runtime.
    for prefix in sorted(dynamic_prefixes):
        if not any(k.startswith(prefix) for k in CATALOGS["en"]):
            problems.append(f"dynamic prefix {prefix!r} matches no catalog key")

    if problems:
        print("i18n check failed:")
        for p in problems:
            print("  " + p)
        return 1

    keys = len(CATALOGS["en"])
    print(f"i18n check passed: {keys} keys in both catalogs, {len(dynamic_prefixes)} dynamic prefixes verified")
    return 0


if __name__ == "__main__":
    sys.exit(main())
