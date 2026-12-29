# Changelog — Fused Critical Core (NeoForge 1.21.1)

发布脚本（`.github/workflows/build.yml`）只取本文件中与标签 / 版本号对应的 `## ` 段落作为
GitHub Release 与 CurseForge 的 changelog，请按版本段落维护。

## 1.0.5

- Added `CritParametersEvent` on the game event bus before the critical tier roll. Listeners can adjust critical chance and damage for this hit without changing entity attributes.
- Exposes base critical chance, original and current parameters, attacker, target and damage source. The existing `CritSettledEvent` and tier lookup remain available.

## 1.0.4

- Display name is now `Fused Critical` (was `Fused Critical Core`), matching the CurseForge project name.
- Source repository renamed to `xlxyvergil/Fused-Critical-Core`; the issue tracker link points there.
- No behaviour change: `fusedcritical:crit_chance` / `fusedcritical:crit_damage` and the tiered settlement are untouched.

## 1.0.3

- Mod description rewritten in English, and it no longer states that the core ships as a jar-in-jar: it is installed as a standalone mod next to a host such as Fused Critical Tuning.

- Version unified with the 1.20.1 branch: both loaders now ship as `1.0.3` (the 1.21.1 branch was `1.0.2`).
- Shipped jar renamed to `fusedcrit-core-1.0.3-1.21.1.jar` so both loaders are distinguishable by file name.
- No behaviour change: `fusedcritical:crit_chance` / `fusedcritical:crit_damage` registration and tiered critical settlement are identical to 1.0.2.
- Release automation added: pushing tag `v1.0.3-1.21.1` builds and uploads the jar to CurseForge.
