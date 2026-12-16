# 发布指南

## 当前版本：3.0.0

- 库版本：`3.0.0`（versionCode `300`）
- Git Tag：`v3.0.0`
- 发布渠道：**JitPack**
- Maven 坐标：
  - groupId：`com.github.foyuexiaoerbuyu`
  - artifactId：`okhttputils`
  - version：`3.0.0`（依赖时使用 Tag `v3.0.0`）
- Java 包名：`com.github.foyuexiaoerbuyu.okhttputils`
- 运行时依赖：`com.squareup.okhttp3:okhttp:4.12.0`（由 pom 自动传递）

### 使用方依赖

```gradle
repositories {
    maven { url 'https://www.jitpack.io' }
}

dependencies {
    implementation 'com.github.foyuexiaoerbuyu:okhttputils:v3.0.0'
}
```

## 产物构建（本地验证）

```bash
# 需要 JDK 17（本机：D:\01App\01dev\zip_jdk\jdk-17.0.20.1+1）
./gradlew :okhttputils:assembleRelease
./gradlew :okhttputils:publishToMavenLocal
```

构建完成后：
- AAR 产物：`okhttputils/build/outputs/aar/okhttputils-release.aar`
- 本地 pom：`~/.m2/repository/com/github/foyuexiaoerbuyu/okhttputils/3.0.0/okhttputils-3.0.0.pom`
- 已核验 pom 带出 OkHttp `4.12.0`（compile scope）

## 发布前检查

- [x] `:okhttputils:assembleRelease` 构建通过
- [x] `:sample-okhttp:assembleDebug` 构建通过
- [x] `publishToMavenLocal` 生成的 pom 坐标 / packaging(aar) / OkHttp 依赖正确
- [x] 包名迁移到 `com.github.foyuexiaoerbuyu.okhttputils`，代码与配置无旧包名残留
- [x] 混淆规则指向新包前缀
- [ ] （建议）补充核心接口的单元测试
- [ ] （建议，公开发布前）核对 LICENSE 合规，保留原始版权声明
- [ ] 确认 `HttpsUtils` 中「信任所有证书」的便捷方法不会在生产环境被调用

## 发布步骤（JitPack）

1. 提交并推送全部改动到 `origin`（远程：`https://github.com/foyuexiaoerbuyu/okhttputils.git`）：

   ```bash
   git add -A
   git commit -m "Migrate package to com.github.foyuexiaoerbuyu.okhttputils, publish to JitPack 3.0.0"
   git tag v3.0.0
   git push origin master --tags
   ```

2. 打开 JitPack 构建页面 `https://jitpack.io/#foyuexiaoerbuyu/okhttputils`，找到 Tag `v3.0.0`，点击 **Get** 触发在线构建。
3. 查看构建日志：绿色即构建成功；产物 AAR 与 pom 已由 JitPack 托管，使用方可直接按上面的坐标引入。
4. 若 JitPack 构建失败，按日志排查（常见：JDK 版本、AGP 兼容、wrapper 可达性），修复后重新打 Tag。

## 3.0.0 更新说明

```text
## 升级内容
- 包名迁移：com.zhy.http.okhttp → com.github.foyuexiaoerbuyu.okhttputils（不兼容版本）
- 接入 JitPack 发布，坐标 com.github.foyuexiaoerbuyu:okhttputils
- 适配 OkHttp 4.12.0，构建链 AGP 8.6.0 / Gradle 8.11.1 / JDK 17 / compileSdk 34
- minSdk 提升至 21
- 修复响应体空指针风险，移除对 OkHttp internal 包的依赖
- 清理 .idea、*.iml 等 IDE 遗留文件

## 迁移说明
旧包名 com.zhy.http.okhttp.* 在 3.0.0 不再提供；请将 import 替换为
com.github.foyuexiaoerbuyu.okhttputils.*。类名与常用 API 保持不变。

## 依赖
OkHttp 4.12.0 由 pom 自动传递；若工程已自行引入 OkHttp，版本以工程声明为准。
```

## 历史版本：2.7.0（GitHub Release AAR）

- Release：`v2.7.0`，附件 `okhttputils-2.7.0.aar`
- 下载：`https://github.com/foyuexiaoerbuyu/okhttputils/releases/download/v2.7.0/okhttputils-2.7.0.aar`
- 旧包名 `com.zhy.http.okhttp`，AAR 不内置 OkHttp，使用方需自行声明 `com.squareup.okhttp3:okhttp:4.12.0`。

## 注意事项

- JitPack 按 Git Tag 构建，不要在已发布的 Tag 上移动或覆盖；修复后请新建 Tag。
- 若后续接入 Maven Central，需要 Sonatype 账号、域名校验、GPG 签名与审核；当前 JitPack 方案无需签名。
