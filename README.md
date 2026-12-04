# maven —— fusedcrit-core 的构件仓库

本分支只存放已发布的 jar / pom，供宿主 mod 以坐标方式依赖（经 jarJar 内嵌）。
内容由 `gradlew publish`（在 `1.20.1` 或 `1.21.1` 分支的检出里运行）写入同级 `maven-branch` worktree 后提交。

## 坐标

| Minecraft | 坐标 |
| --- | --- |
| 1.20.1 | `com.xlxyvergil:fusedcrit-core-1.20.1:1.0.3` |
| 1.21.1 | `com.xlxyvergil:fusedcrit-core-1.21.1:1.0.2` |

## 消费方式（1.20.1 Forge 示例）

```groovy
repositories {
    maven {
        url = uri("https://raw.githubusercontent.com/xlxyvergil/fusedcrit-core/maven/")
        content { includeGroup "com.xlxyvergil" }
    }
}
dependencies {
    jarJar(implementation(fg.deobf("com.xlxyvergil:fusedcrit-core-1.20.1:1.0.0"))) {
        jarJar.ranged(it, "[1.0,2.0)")
    }
}
```