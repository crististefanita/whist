#!/usr/bin/env python3
"""Stage shared sources with a guarded, iOS-only J2ObjC 3.1 syntax adaptation."""

import hashlib
import json
from pathlib import Path
import sys


INLINE_BUDGET = """        var budget = new Budget(switch (remaining) {
            case 3 -> THREE_TRICK_PROOF_NODES;
            case 4 -> FOUR_TRICK_PROOF_NODES;
            default -> Integer.MAX_VALUE;
        }, remaining == 4);"""
LOCAL_BUDGET = """        int proofNodes = switch (remaining) {
            case 3 -> THREE_TRICK_PROOF_NODES;
            case 4 -> FOUR_TRICK_PROOF_NODES;
            default -> Integer.MAX_VALUE;
        };
        var budget = new Budget(proofNodes, remaining == 4);"""
ADAPTED_PATH = "ro/whistlab/core/ai/zero/ZeroMatchReserve.java"


def adapt(relative_path, source):
    if relative_path != ADAPTED_PATH:
        return source
    # 3.1 emits a bare C switch inside a constructor call. A local initializer
    # takes its supported translation path and preserves the same evaluation.
    if source.count(INLINE_BUDGET) != 1:
        raise ValueError("The pinned J2ObjC syntax adaptation needs review: budget source changed")
    return source.replace(INLINE_BUDGET, LOCAL_BUDGET, 1)


def stage(repo, destination):
    records = []
    seen = set()
    for module in ("game-core", "card-table-names", "ios-bridge"):
        source_root = repo / "whist-lab-app" / module / "src/main/java"
        for source in sorted(source_root.rglob("*.java")):
            relative = source.relative_to(source_root).as_posix()
            if relative in seen:
                raise ValueError("Duplicate staged Java path: " + relative)
            seen.add(relative)
            original = source.read_bytes()
            staged = adapt(relative, original.decode("utf-8").replace("\r\n", "\n")).encode("utf-8")
            target = destination / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(staged)
            records.append({"path": source.relative_to(repo).as_posix(),
                            "sourceSha256": hashlib.sha256(original).hexdigest(),
                            "stagedSha256": hashlib.sha256(staged).hexdigest(),
                            "syntaxAdapted": relative == ADAPTED_PATH})
    if ADAPTED_PATH not in seen:
        raise ValueError("The pinned compatibility source is missing")
    return records


if __name__ == "__main__":
    root = Path(__file__).resolve().parents[2]
    output = Path(sys.argv[1]).resolve()
    output.mkdir(parents=True, exist_ok=True)
    records = stage(root, output)
    (output.parent / "java-source-provenance.json").write_text(
        json.dumps({"compiler": "J2ObjC 3.1", "sources": records}, indent=2) + "\n", encoding="utf-8")
    print("Staged", len(records), "shared Java sources; original checkout files unchanged")
