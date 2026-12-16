# okhttp-utils（升级版 fork）

对 OkHttp 的封装库。本仓库基于原项目 [hongyangAndroid/okhttp-utils](https://github.com/hongyangAndroid/okhttp-utils)（作者 zhy）升级维护，原项目已停止维护。

> 升级后适配信息：
> - OkHttp `4.12.0`
> - minSdk `21`，compileSdk `34`，Java 8
> - Android Gradle Plugin `8.6.0` / Gradle `8.11.1` / JDK `17` 构建
> - 版本号 `3.0.0`
> - 包名已从旧 `com.zhy.http.okhttp` 迁移到 `com.github.foyuexiaoerbuyu.okhttputils`（`3.0.0` 为不兼容版本，旧包名类不再提供）

## 引入方式

> 注意：旧版发布到 JCenter/Bintray 的坐标 `com.zhy:okhttputils:2.6.2` 已随 JCenter 关停而失效。

### 方式一：JitPack（推荐，`3.0.0` 起）

```gradle
repositories {
    maven { url 'https://www.jitpack.io' }
}

dependencies {
    implementation 'com.github.foyuexiaoerbuyu:okhttputils:v3.0.0'
}
```

> JitPack 会通过 pom 自动传递 OkHttp `4.12.0`，无需再手动声明；若你的工程已自行引入 OkHttp，版本以工程声明为准。

源码包名：

```java
import com.github.foyuexiaoerbuyu.okhttputils.OkHttpUtils;
import com.github.foyuexiaoerbuyu.okhttputils.callback.StringCallback;
// 其余类同包名前缀 com.github.foyuexiaoerbuyu.okhttputils.*
```

### 方式二：直接使用 Release AAR（历史 `2.7.0`）

早期 `2.7.0` 提供离线 AAR：在 GitHub Release 下载 `okhttputils-2.7.0.aar`，放入 `app/libs/` 目录后在模块 `build.gradle` 引入（AAR 本身不打包 OkHttp，需显式声明）：

```gradle
android {
    // ...
    repositories {
        flatDir { dirs 'libs' }
    }
}

dependencies {
    implementation(name: 'okhttputils-2.7.0', ext: 'aar')
    implementation 'com.squareup.okhttp3:okhttp:4.12.0'
}
```

## 功能

* 一般的 GET / POST 请求
* 表单文件上传
* 文件下载、图片加载
* 上传 / 下载进度回调
* 取消单个请求、按 Tag 取消请求
* 自定义 Callback
* 支持 HEAD、DELETE、PATCH、PUT
* Session / Cookie 保持
* 自签名 HTTPS 证书配置

## 配置 OkHttpClient

默认使用 OkHttp 默认配置生成客户端；如需自定义，在 `Application` 中调用 `initClient`：

```java
OkHttpClient okHttpClient = new OkHttpClient.Builder()
        .connectTimeout(10000L, TimeUnit.MILLISECONDS)
        .readTimeout(10000L, TimeUnit.MILLISECONDS)
        .build();

OkHttpUtils.initClient(okHttpClient);
```

## Cookie

```java
CookieJarImpl cookieJar = new CookieJarImpl(new PersistentCookieStore(getApplicationContext()));
OkHttpClient okHttpClient = new OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .build();
OkHttpUtils.initClient(okHttpClient);
```

内置实现：`PersistentCookieStore`、`SerializableHttpCookie`、`MemoryCookieStore`；也可自行实现 `CookieJar`。

## 日志

通过拦截器配置：

```java
OkHttpClient okHttpClient = new OkHttpClient.Builder()
        .addInterceptor(new LoggerInterceptor("TAG"))
        .build();
OkHttpUtils.initClient(okHttpClient);
```

## HTTPS

> **安全警告**：`HttpsUtils.getSslSocketFactory(null, null, null)` 会信任所有证书，仅可用于调试，切勿在生产环境使用。生产环境请传入服务器证书做单向校验，或配置双向认证。

```java
HttpsUtils.SSLParams sslParams = HttpsUtils.getSslSocketFactory(证书的 inputstream, null, null);
OkHttpClient okHttpClient = new OkHttpClient.Builder()
        .sslSocketFactory(sslParams.sSLSocketFactory, sslParams.trustManager)
        .build();
OkHttpUtils.initClient(okHttpClient);
```

## 常用用法

### GET

```java
OkHttpUtils.get()
        .url(url)
        .addParams("username", "hyman")
        .build()
        .execute(new StringCallback() {
            @Override
            public void onError(Call call, Exception e, int id) { }

            @Override
            public void onResponse(String response, int id) { }
        });
```

### POST 表单

```java
OkHttpUtils.post()
        .url(url)
        .addParams("username", "hyman")
        .addParams("password", "123")
        .build()
        .execute(callback);
```

### POST JSON

```java
OkHttpUtils.postString()
        .url(url)
        .content(new Gson().toJson(new User("zhy", "123")))
        .mediaType(MediaType.parse("application/json; charset=utf-8"))
        .build()
        .execute(new MyStringCallback());
```

### 上传文件（表单）

```java
OkHttpUtils.post()
        .addFile("mFile", "messenger_01.png", file)
        .url(url)
        .build()
        .execute(new MyStringCallback());
```

### 下载文件

```java
OkHttpUtils.get()
        .url(url)
        .build()
        .execute(new FileCallBack(dirPath, "gson-2.2.1.jar") {
            @Override
            public void inProgress(float progress, long total, int id) { }

            @Override
            public void onError(Call call, Exception e, int id) { }

            @Override
            public void onResponse(File file, int id) { }
        });
```

### 显示图片

```java
OkHttpUtils.get()
        .url(url)
        .build()
        .execute(new BitmapCallback() {
            @Override
            public void onError(Call call, Exception e, int id) { }

            @Override
            public void onResponse(Bitmap bitmap, int id) { }
        });
```

### 进度回调

```java
new Callback<T>() {
    @Override
    public void inProgress(float progress, long total, int id) {
        // progress: 0 ~ 1
    }
}
```

### HEAD / DELETE / PUT / PATCH

```java
OkHttpUtils.put()
        .url(url)
        .requestBody(RequestBody.create(null, "may be something"))
        .build()
        .execute(new MyStringCallback());
```

### 同步请求

```java
Response response = OkHttpUtils.get()
        .url(url)
        .tag(this)
        .build()
        .execute();
```

### 取消请求

```java
RequestCall call = OkHttpUtils.get().url(url).build();
call.cancel();

// 按 Tag 批量取消
OkHttpUtils.cancelTag(this);
```

## 混淆

```proguard
# okhttputils
-dontwarn com.github.foyuexiaoerbuyu.okhttputils.**
-keep class com.github.foyuexiaoerbuyu.okhttputils.** { *; }

# OkHttp
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }

# Okio
-dontwarn okio.**
-keep class okio.** { *; }
```

## 本地构建

```bash
# 需要 JDK 17
./gradlew :okhttputils:assembleRelease
# 产物：okhttputils/build/outputs/aar/okhttputils-release.aar
```

## 许可

继承原项目 LICENSE（Apache License 2.0）。本 fork 的修改部分同样按该许可证发布；再次分发请保留原始版权声明。
