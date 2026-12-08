# Fused Critical（fusedcrit-core）

Fused Critical 的暴击核心 —— 一个独立的 Minecraft mod（modid `fusedcritical`）：
注册 `fusedcritical:crit_chance` / `fusedcritical:crit_damage` 两个属性，并完成暴击抽签与倍率结算。
宿主 mod（Fused Critical Tuning）在编译期按 CurseForge 坐标依赖本构件，运行时由玩家把本构件作为独立 mod 安装。

## 分支

| 分支 | Minecraft | 平台 | 构建 | 发布坐标 |
| --- | --- | --- | --- | --- |
| `1.20.1` | 1.20.1 | Forge 47.4.13（ForgeGradle 6，JDK 17） | `gradlew build` | `com.xlxyvergil:fusedcrit-core-1.20.1:1.0.0` |
| `1.21.1` | 1.21.1 | NeoForge 21.1.248（ModDevGradle，JDK 21） | `gradlew build` | `com.xlxyvergil:fusedcrit-core-1.21.1:1.0.0` |
| `maven` | — | — | — | 产物仓库：`https://raw.githubusercontent.com/xlxyvergil/Fused-Critical-Core/maven/` |

## 发布到 maven 分支

```bash
# 在仓库根目录把 maven 分支检出为同级工作树
git worktree add ../maven-branch maven
# 构建并发布（1.20.1 会先 reobf，产出的 jar 即生产用 SRG jar）
gradlew :publish
# 提交并推送产物
```

宿主侧依赖写法（1.20.1）：本构件已上架 CurseForge（project 1859610），宿主按 curse.maven 坐标在编译期依赖，
运行时由玩家把本构件作为独立 mod 安装，不再 jarJar 内嵌。

```groovy
repositories {
    maven {
        name = "CurseForge"
        url = "https://www.cursemaven.com"
        content { includeGroup "curse.maven" }
    }
}
dependencies {
    // 生产 jar 是 SRG，1.20.1 必须套 fg.deobf
    implementation fg.deobf("curse.maven:fused-critical-1859610:10135889")
}
```

## 说明

- 核心不含配置文件、网络包、粒子与任何兼容层，这些都在宿主里。
- 属性 id 与 lang 键保持 `fusedcritical` 命名空间，老存档/老配置无需迁移。