# 发布指南（Pure-Java / JVM 版）

## 当前版本：3.0.0-jvm（分支 `pure-java`，Tag `v3.0.0-jvm`）

- 模块类型：Gradle `java-library`，产物为标准 `jar`（含 sources jar）
- Maven 坐标：
  - groupId：`com.github.foyuexiaoerbuyu`
  - artifactId：`okhttputils`
  - version：`3.0.0`
- Java 包名：`com.github.foyuexiaoerbuyu.okhttputils`
- 运行时依赖：`com.squareup.okhttp3:okhttp:4.12.0`（由 pom 自动传递）

### 使用方依赖

```gradle
repositories {
    maven { url 'https://www.jitpack.io' }
}

dependencies {
    implementation 'com.github.foyuexiaoerbuyu:okhttputils:v3.0.0-jvm'
}
```

## 产物构建（本地验证）

```bash
# 需要 JDK 17
./gradlew :okhttputils:jar
./gradlew :okhttputils:publishToMavenLocal
```

构建完成后：
- jar 产物：`okhttputils/build/libs/okhttputils.jar`
- sources：`okhttputils/build/libs/okhttputils-sources.jar`
- 本地 pom：`~/.m2/repository/com/github/foyuexiaoerbuyu/okhttputils/3.0.0/okhttputils-3.0.0.pom`
- 已核验 pom 带出 OkHttp `4.12.0`（compile scope），默认打包方式 jar

## 发布前检查

- [x] `:okhttputils:build`（compileJava / jar / sourcesJar）构建通过
- [x] `publishToMavenLocal` 生成的 pom 坐标、jar 打包、OkHttp 依赖正确
- [x] 源码无任何 `android.*` import 或引用
- [x] 已删除 Android 专属类：`BitmapCallback`、`ImageUtils`、`PersistentCookieStore`、`SerializableHttpCookie`
- [x] 已移除 Android 示例模块 `sample-okhttp` 与库 `AndroidManifest.xml`、proguard 文件
- [ ] （建议）补充核心接口的单元测试
- [ ] （建议，公开发布前）核对 LICENSE 合规，保留原始版权声明
- [ ] 确认 `HttpsUtils` 中「信任所有证书」的便捷方法不会在生产环境被调用

## 与 Android 版（master 分支）的差异

| 项 | master（Android） | pure-java（本分支） |
|---|---|---|
| 模块类型 | `com.android.library`，AAR | `java-library`，jar |
| 线程回调 | Handler 切主线程 | 缓存线程池派发 |
| 图片加载 | `BitmapCallback` / `ImageUtils` | 已移除 |
| Cookie 持久化 | `PersistentCookieStore`（SharedPreferences） | 仅 `MemoryCookieStore`（内存） |
| 示例 | Android `sample-okhttp` | 已移除 |

## 发布步骤（JitPack）

1. 提交并推送本分支到 `origin`（远程：`https://github.com/foyuexiaoerbuyu/okhttputils.git`）：

   ```bash
   git add -A
   git commit -m "Pure-Java port: remove Android dependencies, publish as jar"
   git push origin pure-java
   ```

2. 如需固定版本，打 Tag 后推送：

   ```bash
   git tag v3.0.0-jvm
   git push origin v3.0.0-jvm
   ```

3. 打开 JitPack 页面 `https://jitpack.io/#foyuexiaoerbuyu/okhttputils`，选择分支或 Tag 触发在线构建；绿色即成功，产物 jar 与 pom 由 JitPack 托管。
4. 若 JitPack 构建失败，按日志排查（常见：JDK 版本、Gradle/AGP 兼容、wrapper 可达性），修复后重新推送。

## 3.0.0 JVM 版更新说明

```text
## 改动
- 模块从 Android library 改为纯 java-library，产物 jar，无 android.* 依赖
- 回调派发由 Android 主线程 Handler 改为缓存线程池
- 移除图片加载（BitmapCallback、ImageUtils）
- 移除 SharedPreferences 持久化 Cookie（PersistentCookieStore、SerializableHttpCookie），仅保留内存实现
- Uri / TextUtils / Log 等 Android API 替换为 OkHttp HttpUrl、原生判空、System.err
- 移除 Android 示例模块与 Manifest、proguard 文件

## 依赖
OkHttp 4.12.0 由 pom 自动传递；若工程已自行引入 OkHttp，版本以工程声明为准。
```

## 注意事项

- 不要在已发布的 Tag 上移动或覆盖；修复后请新建 Tag。
- 本分支不提供 Android UI 相关能力；Android 工程请使用 `master` 分支的 AAR 坐标。
