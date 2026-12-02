# Project configuration

## Overview

This directory owns project-wide configuration and policy inputs. Module-specific release and signing policy remains with `release-tools`; generated results stay outside source directories.

## Configuration ownership

| Input | Owner and effect |
|---|---|
| [atf.yaml](atf.yaml) | Common library settings: Reporting display limits and project-relative output/Kit paths. |
| [Governance policy](atf-governance-policy.json) | Documentation language, source inventory and reviewed quality contracts. |
| [Documentation ownership](documentation-ownership.json) | Entry guides and the single owner of each extracted mechanism. |
| [Test collections](test-collections.json) | Executable owners, selection boundaries and resource budgets. |
| [Bilingual review](documentation-editions.json) | Commit-bound EN/RO document inventories. |
| [Release policy](../release-tools/config/README.md) | RAG and publication configuration owned by the release module. |

## Canonical YAML and discovery

- Keep one default at `config/atf.yaml`; root `atf.yaml`, root `atf.yml` and `config/atf.yml` compete with discovery and are rejected by project governance.
- Core, Reporting, Console and Kit discover this file from the checkout root and declared Maven module directories. Explicit library properties or environment paths retain their documented precedence.
- Preserve the Reporting limits of 240 assertion characters and 32768 body characters. `reporting.extent.outputDirectoryBase: project` and `testKit.baseDirectory: project` retain project-relative path semantics after relocation.
- Launchers stage the complete `config/` directory. They supply external build/evidence paths; moving the YAML does not authorize generated files inside this directory.
- [Configuration components](../atf-tests/src/test/java/atf/tests/governance/configuration/ConfigurationLocationComponentTest.java) check module discovery, duplicate/missing defaults, explicit overrides, path escapes and launcher wiring without Android.

[Project map](../README.md) · [Documentation governance](../docs/governance/ATF_Documentation.md)
