# 发布指南（GitHub Release AAR）

## 当前版本

- 库版本：`2.7.0`（versionCode `270`）
- 建议 Git Tag：`v2.7.0`
- 产物：`dist/okhttputils-2.7.0.aar`
- 运行时依赖：`com.squareup.okhttp3:okhttp:4.12.0`（AAR 不内置 OkHttp，使用方需自行声明）

## 产物构建

```bash
# 需要 JDK 17（本机：D:\01App\01dev\zip_jdk\jdk-17.0.20.1+1）
./gradlew :okhttputils:assembleRelease
```

构建完成后：
- 原始产物：`okhttputils/build/outputs/aar/okhttputils-release.aar`
- 版本化副本：`dist/okhttputils-2.7.0.aar`

## 发布前检查

- [x] `:okhttputils:assembleRelease` 构建通过
- [x] `:sample-okhttp:assembleDebug` 构建通过
- [x] 依赖升级到 OkHttp `4.12.0`，minSdk `21`
- [ ] （建议）补充核心接口的单元测试
- [ ] （建议，公开发布前）核对 LICENSE 合规；如避免与原作者坐标冲突，可考虑修改 `groupId` 与 Java 包名
- [ ] 确认 `HttpsUtils` 中「信任所有证书」的便捷方法不会在生产环境被调用

## 发布步骤（网页方式，无需 gh CLI）

1. 提交并推送全部改动到 `origin`（当前远程：`https://github.com/foyuexiaoerbuyu/okhttputils.git`）：

   ```bash
   git add -A
   git commit -m "Upgrade to OkHttp 4.12.0, AGP 8.6 / Gradle 8.11 / JDK 17, version 2.7.0"
   git tag v2.7.0
   git push origin master --tags
   ```

2. 打开仓库页面 → **Releases** → **Draft a new release**。
3. 选择 Tag `v2.7.0`，填写 Release 标题（如 `v2.7.0`）与更新说明。
4. 在附件区上传 `dist/okhttputils-2.7.0.aar`。
5. 发布。

## Release 更新说明模板

```text
## 升级内容
- 适配 OkHttp 4.12.0
- 构建链升级：AGP 8.6.0 / Gradle 8.11.1 / JDK 17 / compileSdk 34
- minSdk 提升至 21
- 修复响应体空指针风险，移除对 OkHttp internal 包的依赖
- 移除已失效的 JCenter/Bintray 发布插件与遗留二进制

## 依赖
本 AAR 不内置 OkHttp，请在使用方工程引入：
implementation 'com.squareup.okhttp3:okhttp:4.12.0'
```

## 后续可选发布渠道

- **JitPack**：推送 Tag 后，在 `build.gradle` 加入 `maven { url 'https://www.jitpack.io' }`，即可按 `com.github.foyuexiaoerbuyu:okhttputils:v2.7.0` 依赖，无需手动上传 AAR。
- **Maven Central**：需要 Sonatype 账号、域名校验、GPG 签名与审核；流程较重，适合长期对外维护时再接入。

## 注意事项

- 直接分发 AAR 时，不会自动传递 OkHttp 依赖；务必在文档/Release 说明中写明需要单独引入 OkHttp 4.12.0。
- 若后续走 Maven/JitPack，需要为库模块补充 `pom` 坐标（groupId / artifactId / version）与依赖声明。
