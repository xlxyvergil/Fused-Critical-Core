# Changelog — Fused Critical Core (NeoForge 1.21.1)

发布脚本（`.github/workflows/build.yml`）只取本文件中与标签 / 版本号对应的 `## ` 段落作为
GitHub Release 与 CurseForge 的 changelog，请按版本段落维护。

## 1.0.4

- The mod description in `neoforge.mods.toml` is now English-only, and it no longer claims the core ships embedded as a jar-in-jar: it is installed as a standalone mod next to a host such as Fused Critical Tuning.
- No behaviour change: `fusedcritical:crit_chance` / `fusedcritical:crit_damage` registration and tiered critical settlement are untouched.

## 1.0.3

- Version unified with the 1.20.1 branch: both loaders now ship as `1.0.3` (the 1.21.1 branch was `1.0.2`).
- Shipped jar renamed to `fusedcrit-core-1.0.3-1.21.1.jar` so both loaders are distinguishable by file name.
- No behaviour change: `fusedcritical:crit_chance` / `fusedcritical:crit_damage` registration and tiered critical settlement are identical to 1.0.2.
- Release automation added: pushing tag `v1.0.3-1.21.1` builds and uploads the jar to CurseForge.
