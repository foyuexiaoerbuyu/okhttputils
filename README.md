# okhttp-utils（Pure-Java / JVM 版）

对 OkHttp 的轻量封装库。本分支 `pure-java` 在原 Android 封装基础上去除了全部 Android 框架依赖，可用于普通 Java 服务端、桌面程序、命令行工具等 JVM 工程。

> 适配信息：
> - OkHttp `4.12.0`
> - Java 8+ 字节码，Gradle `8.11.1` / JDK `17` 构建
> - 产物为标准 `jar`（含 sources jar），无 AAR、无 Android 资源、无 `android.*` 引用
> - 包名：`com.github.foyuexiaoerbuyu.okhttputils`
> - 本分支与 `master`（Android AAR 版）并行维护；图片加载、SharedPreferences 持久化等 Android 能力不在本分支提供

## 引入方式

### Gradle（JitPack，按分支）

```gradle
repositories {
    maven { url 'https://www.jitpack.io' }
}

dependencies {
    implementation 'com.github.foyuexiaoerbuyu:okhttputils:pure-java-SNAPSHOT'
}
```

> 打 Tag 后可把版本换成对应 Tag（如 `v3.0.0-jvm`）。JitPack 通过 pom 自动传递 OkHttp `4.12.0`；若工程已自行引入 OkHttp，版本以工程声明为准。

### Maven

```xml
<dependency>
    <groupId>com.github.foyuexiaoerbuyu</groupId>
    <artifactId>okhttputils</artifactId>
    <version>3.0.0</version>
</dependency>
```

源码包名：

```java
import com.github.foyuexiaoerbuyu.okhttputils.OkHttpUtils;
import com.github.foyuexiaoerbuyu.okhttputils.callback.StringCallback;
// 其余类同包名前缀 com.github.foyuexiaoerbuyu.okhttputils.*
```

## 功能

* 一般的 GET / POST 请求
* 表单文件上传
* 文件下载
* 上传 / 下载进度回调
* 取消单个请求、按 Tag 取消请求
* 自定义 Callback
* 支持 HEAD、DELETE、PATCH、PUT
* 内存 Cookie 保持（`MemoryCookieStore`）
* 自签名 HTTPS 证书配置

> 已移除（Android 专属）：`BitmapCallback` / `ImageUtils`（图片加载到 ImageView）、`PersistentCookieStore`（SharedPreferences 持久化）、主线程 Handler 回调（改为线程池派发）。

## 配置 OkHttpClient

默认使用 OkHttp 默认配置生成客户端；如需自定义，在应用初始化时调用 `initClient`：

```java
OkHttpClient okHttpClient = new OkHttpClient.Builder()
        .connectTimeout(10000L, TimeUnit.MILLISECONDS)
        .readTimeout(10000L, TimeUnit.MILLISECONDS)
        .build();

OkHttpUtils.initClient(okHttpClient);
```

回调默认在缓存线程池中派发；如需自定义执行器，可通过 `OkHttpUtils.getInstance().getDelivery()` 获取当前 Executor。

## Cookie

本分支仅提供内存实现 `MemoryCookieStore`；进程结束后 Cookie 不保留。如需持久化，可自行实现 `CookieStore` 接口。

```java
CookieJarImpl cookieJar = new CookieJarImpl(new MemoryCookieStore());
OkHttpClient okHttpClient = new OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .build();
OkHttpUtils.initClient(okHttpClient);
```

## 日志

通过拦截器配置，日志输出到 `System.err`：

```java
OkHttpClient okHttpClient = new OkHttpClient.Builder()
        .addInterceptor(new LoggerInterceptor("TAG"))
        .build();
OkHttpUtils.initClient(okHttpClient);
```

## HTTPS

> **安全警告**：`HttpsUtils.getSslSocketFactory(null, null, null)` 会信任所有证书，仅可用于调试，切勿在生产环境使用。生产环境请传入服务器证书做单向校验，或配置双向认证。

```java
HttpsUtils.SSLParams sslParams = HttpsUtils.getSslSocketFactory(证书的 InputStream, null, null);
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

## 本地构建

```bash
# 需要 JDK 17
./gradlew :okhttputils:jar
# 产物：okhttputils/build/libs/okhttputils.jar（另含 okhttputils-sources.jar）

# 发布到本地 Maven 仓库
./gradlew :okhttputils:publishToMavenLocal
```

## 许可

继承原项目 LICENSE（Apache License 2.0）。本 fork 的修改部分同样按该许可证发布；再次分发请保留原始版权声明。
