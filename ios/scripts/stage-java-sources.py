#!/usr/bin/env python3
"""Stage shared sources with a guarded, iOS-only J2ObjC 3.1 syntax adaptation."""

import hashlib
import json
from pathlib import Path
import re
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
PLAYED_CARD_PATH = "ro/whistlab/core/model/PlayedCard.java"
PLAYED_CARD_EQUALS = """
    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof PlayedCard)) return false;
        PlayedCard other = (PlayedCard) value;
        return seat == other.seat && java.util.Objects.equals(card, other.card);
    }
"""
COMPACT_RECORDS = {
    "ro/whistlab/core/ai/engine/MonteCarloAi.java": {"View", "BidDecision", "Decision"},
    "ro/whistlab/core/ai/engine/OneCardBidBelief.java": {"Domain"},
    "ro/whistlab/core/ai/policy/NormalBidPolicy.java": {"Observation"},
    "ro/whistlab/core/ai/policy/NormalPlayPolicy.java": {"Observation"},
    "ro/whistlab/core/config/GameConfig.java": {"GameConfig"},
    "ro/whistlab/core/model/Card.java": {"Card"},
    "ro/whistlab/core/model/PlayedCard.java": {"PlayedCard"},
    "ro/whistlab/core/session/GameSession.java": {"PlayerSnapshot", "Snapshot", "PlayerState", "SaveState"},
    "ro/whistlab/core/session/ScoreHistory.java": {"ScoreHistory"},
}


def mask_java(source):
    tokens = r'"""[\s\S]*?"""|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|//[^\n]*|/\*[\s\S]*?\*/'
    return re.sub(tokens, lambda match: re.sub(r"[^\n]", " ", match.group()), source)


def closing_delimiter(masked, opening, left, right):
    depth = 0
    for index in range(opening, len(masked)):
        if masked[index] == left:
            depth += 1
        elif masked[index] == right:
            depth -= 1
            if depth == 0:
                return index
    raise ValueError("Unbalanced Java declaration in the pinned compatibility source")


def expand_compact_constructors(source, expected):
    masked = mask_java(source)
    edits = []
    found = set()
    for constructor in re.finditer(r"(?m)^([ \t]*)(public|private|protected)\s+(\w+)\s*\{", masked):
        indent, visibility, name = constructor.groups()
        headers = list(re.finditer(r"\brecord\s+" + re.escape(name) + r"\s*\(", masked))
        if not headers:
            continue
        if len(headers) != 1 or name in found:
            raise ValueError("Ambiguous compact record constructor: " + name)
        found.add(name)
        opening = headers[0].end() - 1
        closing = closing_delimiter(masked, opening, "(", ")")
        components = []
        depth, start = 0, opening + 1
        for index in range(start, closing + 1):
            char = masked[index]
            if char == "<":
                depth += 1
            elif char == ">":
                depth -= 1
            elif index == closing or (char == "," and depth == 0):
                component = source[start:index].strip()
                parts = component.rsplit(None, 1)
                if len(parts) != 2 or not re.fullmatch(r"[A-Za-z_$][\w$]*", parts[1]):
                    raise ValueError("Unsupported record component: " + component)
                components.append((component, parts[1]))
                start = index + 1
        body_open = constructor.end() - 1
        body_close = closing_delimiter(masked, body_open, "{", "}")
        body = source[body_open + 1:body_close].rstrip()
        parameters = ", ".join(component for component, _ in components)
        assignments = "".join("\n" + indent + "    this." + field + " = " + field + ";" for _, field in components)
        replacement = (indent + visibility + " " + name + "(" + parameters + ") {" +
                       body + assignments + "\n" + indent + "}")
        edits.append((constructor.start(), body_close + 1, replacement))
    if found != expected:
        raise ValueError("The pinned compact record inventory needs review: " + str(sorted(found)))
    for start, end, replacement in reversed(edits):
        source = source[:start] + replacement + source[end:]
    return source


def adapt(relative_path, source):
    source = expand_compact_constructors(source, COMPACT_RECORDS.get(relative_path, set()))
    if relative_path == PLAYED_CARD_PATH:
        masked = mask_java(source)
        declaration = re.search(r"\brecord\s+PlayedCard\s*\(int seat, Card card\)\s*\{", masked)
        if not declaration or re.search(r"\bboolean\s+equals\s*\(", masked):
            raise ValueError("The pinned PlayedCard value-equality adaptation needs review")
        closing = closing_delimiter(masked, declaration.end() - 1, "{", "}")
        # 3.1's generated equals compares a nested Card by identity. Java record
        # equality requires its value comparison, including after deserialization.
        source = source[:closing] + PLAYED_CARD_EQUALS + source[closing:]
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
                            "syntaxAdapted": relative == ADAPTED_PATH or relative in COMPACT_RECORDS})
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
