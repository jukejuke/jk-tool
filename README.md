# JK Tool

JK Tool 是一个基于 Java 的工具库，提供了丰富的功能模块，包括地理编码服务、坐标转换、通用工具类、七牛云对象存储工具、加密解密工具、系统工具类和API响应封装等。该项目适用于需要集成各种工具功能的 Java 应用程序。

## 快速开始

### 环境要求

- **JDK 11 或更高版本**
- **Maven 3.0+**

### 添加依赖

#### Maven

在项目的 `pom.xml` 文件中添加以下依赖：

```xml
<dependency>
    <groupId>io.github.jukejuke</groupId>
    <artifactId>jk-tool</artifactId>
    <version>0.0.7</version>
</dependency>
```

#### Gradle

```gradle
implementation 'io.github.jukejuke:jk-tool:0.0.5'
```

#### 直接下载

点击以下链接，下载 `jk-tool-X.X.X.jar` 即可：

- [Maven中央库](https://repo1.maven.org/maven2/io/github/jukejuke/jk-tool/0.0.7/)

## 核心功能模块

### 地理编码服务

#### 高德地图服务

##### 反地理编码

将经纬度转换为结构化地址信息：

```java
// 初始化反地理编码器
AmapRegeoCoder amapRegeoCoder = new AmapRegeoCoder.Builder("your_api_key").build();

// 执行反地理编码
AmapResponse response = amapRegeoCoder.reverseGeocode(116.397428, 39.90923);

// 解析响应结果
if (response.isSuccess()) {
    System.out.println("地址：" + response.getAddress());
    System.out.println("省份：" + response.getProvince());
    System.out.println("城市：" + response.getCity());
    System.out.println("区县：" + response.getDistrict());
    System.out.println("街道：" + response.getStreet());
    System.out.println("门牌号：" + response.getNumber());
}
```

##### 地理编码

将地址信息转换为经纬度：

```java
// 初始化地理编码器
AmapGeoCoder amapGeoCoder = new AmapGeoCoder.Builder("your_api_key").build();

// 执行地理编码
AmapGeoResponse response = amapGeoCoder.geoCode("北京市");

// 解析响应结果
if (response.isSuccess() && response.getGeocodes() != null && !response.getGeocodes().isEmpty()) {
    AmapGeoResponse.Geocode geocode = response.getGeocodes().get(0);
    System.out.println("经度：" + geocode.getLocation().split(",")[0]);
    System.out.println("纬度：" + geocode.getLocation().split(",")[1]);
    System.out.println("格式化地址：" + geocode.getFormattedAddress());
}
```

##### 区域查询

根据关键字查询区域信息：

```java
// 初始化区域查询器
AmapDistrictQuery districtQuery = new AmapDistrictQuery.Builder("your_api_key").build();

// 执行区域查询
DistrictResponse response = districtQuery.query("北京市");

// 解析响应结果
if (response.isSuccess() && response.getDistricts() != null && !response.getDistricts().isEmpty()) {
    for (DistrictResponse.District district : response.getDistricts()) {
        System.out.println("区域名称：" + district.getName());
        System.out.println("区域编码：" + district.getAdcode());
        System.out.println("中心点：" + district.getCenter());
    }
}
```

##### 坐标转换

通过API进行坐标转换：

```java
// 初始化坐标转换器
AmapCoordinateConverter converter = new AmapCoordinateConverter.Builder("your_api_key").build();

// 执行坐标转换 (WGS84转GCJ02)
CoordinateConverterResponse response = converter.convert(116.397428, 39.90923, "wgs84", "gcj02");

// 解析响应结果
if (response.isSuccess()) {
    System.out.println("转换后经度：" + response.getLocations().get(0).getLongitude());
    System.out.println("转换后纬度：" + response.getLocations().get(0).getLatitude());
}
```

##### POI搜索

根据关键字、分类、区域等条件搜索兴趣点信息：

```java
// 初始化POI搜索器
AmapPoiSearcher poiSearcher = new AmapPoiSearcher.Builder("your_api_key").build();

// 构建搜索参数
AmapPoiSearcher.SearchParams params = new AmapPoiSearcher.SearchParams();
params.setKeywords("餐饮");
params.setCity("北京");
params.setPageSize(20);
params.setPageNum(1);

// 执行POI搜索
AmapPoiResponse response = poiSearcher.search(params);

// 解析响应结果
if (response.isSuccess() && response.getPois() != null && !response.getPois().isEmpty()) {
    for (AmapPoiResponse.Poi poi : response.getPois()) {
        System.out.println("名称：" + poi.getName());
        System.out.println("地址：" + poi.getAddress());
        System.out.println("经纬度：" + poi.getLocation());
        System.out.println("电话：" + poi.getTel());
    }
}
```

#### 天地图服务

##### 地理编码与反地理编码

```java
// 初始化天地图地理编码器
TiandituGeocoder tiandituGeocoder = new TiandituGeocoder.Builder("your_api_key").build();

// 执行反地理编码
TiandituResponse response = tiandituGeocoder.reverseGeocode(116.397428, 39.90923);

// 解析响应结果
if (response.isSuccess()) {
    System.out.println("地址：" + response.getFormattedAddress());
    System.out.println("省份：" + response.getProvince());
    System.out.println("城市：" + response.getCity());
    System.out.println("区县：" + response.getDistrict());
}

// 执行地理编码
TiandituGeoResponse geoResponse = tiandituGeocoder.geoCode("北京市");

// 解析响应结果
if (geoResponse.isSuccess() && geoResponse.getLocations() != null && !geoResponse.getLocations().isEmpty()) {
    TiandituGeoResponse.Location location = geoResponse.getLocations().get(0);
    System.out.println("经度：" + location.getLongitude());
    System.out.println("纬度：" + location.getLatitude());
}
```

##### 行政区域查询

```java
// 初始化行政区域查询器
TiandituAdministrative administrative = new TiandituAdministrative.Builder("your_api_key").build();

// 执行行政区域查询
TiandituAdministrativeResponse response = administrative.queryAdministrative("北京市");

// 解析响应结果
if (response.isSuccess() && response.getAdministratives() != null && !response.getAdministratives().isEmpty()) {
    for (TiandituAdministrativeResponse.Administrative admin : response.getAdministratives()) {
        System.out.println("名称：" + admin.getName());
        System.out.println("级别：" + admin.getLevel());
        System.out.println("编码：" + admin.getCode());
    }
}
```

### 坐标转换工具

本地坐标转换，支持WGS-84、GCJ-02、BD-09坐标系之间的转换：

```java
// 创建坐标点
CoordinateConverter.Point wgs84Point = new CoordinateConverter.Point(116.397428, 39.90923); // 北京天安门

// WGS-84转GCJ-02
CoordinateConverter.Point gcj02Point = CoordinateConverter.wgs84ToGcj02(wgs84Point);
System.out.println("GCJ-02坐标: " + gcj02Point);

// GCJ-02转BD-09
CoordinateConverter.Point bd09Point = CoordinateConverter.gcj02ToBd09(gcj02Point);
System.out.println("BD-09坐标: " + bd09Point);

// BD-09转GCJ-02
CoordinateConverter.Point backToGcj02 = CoordinateConverter.bd09ToGcj02(bd09Point);
System.out.println("转回GCJ-02: " + backToGcj02);

// GCJ-02转WGS-84
CoordinateConverter.Point backToWgs84 = CoordinateConverter.gcj02ToWgs84(backToGcj02);
System.out.println("转回WGS-84: " + backToWgs84);
```

### 通用工具类

#### Excel工具

##### 基本导出

```java
// 准备数据
List<User> userList = new ArrayList<>();
userList.add(new User(1, "张三", 25, "zhangsan@example.com"));
userList.add(new User(2, "李四", 30, "lisi@example.com"));

// 定义表头
Map<String, String> headers = new HashMap<>();
headers.put("id", "ID");
headers.put("name", "姓名");
headers.put("age", "年龄");
headers.put("email", "邮箱");

// 导出Excel
try (FileOutputStream fos = new FileOutputStream("users.xlsx")) {
    ExcelUtils.export(userList, headers, "用户列表", fos);
    System.out.println("Excel导出成功");
} catch (Exception e) {
    e.printStackTrace();
}
```

##### 注解配置导出

首先，在实体类上使用 `@ExcelColumn` 注解：

```java
public class User {
    @ExcelColumn(name = "ID", order = 1, width = 10)
    private Integer id;
    
    @ExcelColumn(name = "姓名", order = 2, width = 20)
    private String name;
    
    @ExcelColumn(name = "年龄", order = 3, width = 10, alignment = ExcelAlignment.CENTER)
    private Integer age;
    
    @ExcelColumn(name = "邮箱", order = 4, width = 30)
    private String email;
    
    // 构造方法、getter和setter
}
```

然后，使用注解导出：

```java
// 准备数据
List<User> userList = new ArrayList<>();
userList.add(new User(1, "张三", 25, "zhangsan@example.com"));
userList.add(new User(2, "李四", 30, "lisi@example.com"));

// 导出Excel
try (FileOutputStream fos = new FileOutputStream("users_annotation.xlsx")) {
    ExcelUtils.exportWithAnnotation(userList, "用户列表", fos);
    System.out.println("Excel导出成功");
} catch (Exception e) {
    e.printStackTrace();
}
```

##### 流式导出

适用于处理大型数据集，避免内存溢出：

```java
// 准备大数据集
List<User> userList = new ArrayList<>();
for (int i = 1; i <= 10000; i++) {
    userList.add(new User(i, "用户" + i, 20 + i % 30, "user" + i + "@example.com"));
}

// 流式导出Excel
try (FileOutputStream fos = new FileOutputStream("users_streaming.xlsx")) {
    ExcelUtils.exportWithAnnotationStreaming(userList, "用户列表", fos);
    System.out.println("Excel流式导出成功");
} catch (Exception e) {
    e.printStackTrace();
}
```

##### 流式数据获取导出

通过Supplier接口流式获取数据并导出：

```java
// 模拟数据供应者
AtomicInteger counter = new AtomicInteger(0);
Supplier<User> dataSupplier = () -> {
    int id = counter.incrementAndGet();
    if (id > 10000) {
        return null; // 数据结束
    }
    return new User(id, "用户" + id, 20 + id % 30, "user" + id + "@example.com");
};

// 流式数据获取导出
try (FileOutputStream fos = new FileOutputStream("users_supplier.xlsx")) {
    ExcelUtils.exportWithStream(fos, dataSupplier);
    System.out.println("Excel流式数据获取导出成功");
} catch (Exception e) {
    e.printStackTrace();
}
```

##### 导入功能

```java
// 导入Excel
try (FileInputStream fis = new FileInputStream("users.xlsx")) {
    List<User> userList = ExcelUtils.importFromExcel(fis, User.class);
    System.out.println("Excel导入成功，共导入" + userList.size() + "条数据");
    for (User user : userList) {
        System.out.println(user);
    }
} catch (Exception e) {
    e.printStackTrace();
}
```

##### 流式导入

通过Consumer接口流式处理Excel数据：

```java
// 定义数据消费者
List<User> importedUsers = new ArrayList<>();
Consumer<User> consumer = user -> {
    importedUsers.add(user);
    System.out.println("处理用户：" + user);
};

// 流式导入Excel
try (FileInputStream fis = new FileInputStream("users.xlsx")) {
    ExcelUtils.importWithStream(fis, User.class, consumer);
    System.out.println("Excel流式导入成功，共处理" + importedUsers.size() + "条数据");
} catch (Exception e) {
    e.printStackTrace();
}
```

#### HTTP工具

##### GET请求

```java
// 发送GET请求（无参数）
String response = HttpUtil.get("https://api.example.com/users");
System.out.println("响应内容：" + response);

// 发送GET请求（带参数）
Map<String, Object> params = new HashMap<>();
params.put("page", 1);
params.put("size", 10);
String responseWithParams = HttpUtil.get("https://api.example.com/users", params);
System.out.println("带参数响应内容：" + responseWithParams);

// 发送GET请求（带参数，自定义字符集）
String responseWithCharset = HttpUtil.get("https://api.example.com/users", params, "GBK");
System.out.println("自定义字符集响应内容：" + responseWithCharset);
```

##### POST请求

```java
// 发送POST请求（带参数）
Map<String, Object> postParams = new HashMap<>();
postParams.put("name", "张三");
postParams.put("age", 25);
String postResponse = HttpUtil.post("https://api.example.com/users", postParams);
System.out.println("POST响应内容：" + postResponse);
```

##### POST JSON请求

```java
// 发送POST JSON请求
String json = "{\"name\": \"张三\", \"age\": 25}";
String jsonResponse = HttpUtil.postJson("https://api.example.com/users", json);
System.out.println("POST JSON响应内容：" + jsonResponse);
```

#### 字符串工具

```java
// 字符串判空
String str = "test";
boolean isEmpty = StringUtils.isEmpty(str);
boolean isBlank = StringUtils.isBlank(str);

// 字符串分割
String[] parts = StringUtils.split("a,b,c", ",");

// 字符串连接
String joined = StringUtils.join(Arrays.asList("a", "b", "c"), ",");

// 字符串替换
String replaced = StringUtils.replace("Hello World", "World", "Java");

// 字符串格式化
String formatted = StringUtils.format("Hello, {}!", "World");
```

#### 日期时间工具

```java
// 获取当前时间
Date now = DateUtils.now();

// 日期格式化
String formattedDate = DateUtils.format(now, "yyyy-MM-dd HH:mm:ss");

// 字符串转日期
Date date = DateUtils.parse("2023-01-01 12:00:00", "yyyy-MM-dd HH:mm:ss");

// 日期计算
Date nextDay = DateUtils.addDays(now, 1);
Date lastMonth = DateUtils.addMonths(now, -1);

// 计算时间差
long days = DateUtils.diffDays(now, nextDay);

// 获取互联网标准时间
Date internetTime = InternetTimeUtils.getInternetTime();
```

#### 文件工具

```java
// 文件操作
File file = new File("test.txt");
FileUtils.write(file, "Hello World");
String content = FileUtils.read(file);

// 目录操作
File dir = new File("test");
FileUtils.mkdirs(dir);
List<File> files = FileUtils.listFiles(dir);

// 下载文件
String url = "https://example.com/file.zip";
String savePath = "D:/downloads/file.zip";
DownloadUtil.download(url, savePath);
```

#### 注解工具

提供注解相关的工具类，用于处理注解的解析和应用：

```java
// 扫描指定包下的所有类
Set<Class<?>> classes = AnnotationUtils.scanPackages("com.example");
System.out.println("扫描到的类数量：" + classes.size());

// 获取类上的指定注解
MyAnnotation annotation = AnnotationUtils.getAnnotation(MyClass.class, MyAnnotation.class);
if (annotation != null) {
    System.out.println("注解值：" + annotation.value());
}

// 获取方法上的指定注解
Method method = MyClass.class.getMethod("method");
MyAnnotation methodAnnotation = AnnotationUtils.getAnnotation(method, MyAnnotation.class);
if (methodAnnotation != null) {
    System.out.println("方法注解值：" + methodAnnotation.value());
}
```

#### Bean转换工具

提供对象之间的转换功能，支持不同类型对象之间的属性映射：

```java
// 创建源对象
SourceBean source = new SourceBean();
source.setId(1);
source.setName("张三");
source.setAge(25);

// 转换为目标对象
TargetBean target = BeanConverter.convert(source, TargetBean.class);
System.out.println("转换后的对象：" + target);

// 带映射规则的转换
Map<String, String> mapping = new HashMap<>();
mapping.put("name", "userName"); // 源属性名 -> 目标属性名
TargetBean mappedTarget = BeanConverter.convert(source, TargetBean.class, mapping);
System.out.println("带映射规则的转换结果：" + mappedTarget);

// 批量转换
List<SourceBean> sourceList = new ArrayList<>();
sourceList.add(source);
List<TargetBean> targetList = BeanConverter.convertList(sourceList, TargetBean.class);
System.out.println("批量转换结果数量：" + targetList.size());
```

#### 配置文件处理

提供配置文件的读取和解析功能，支持Properties、YAML和JSON等格式：

```java
// 读取Properties配置文件
Properties props = ConfigUtils.readProperties("config.properties");
String value = props.getProperty("key");
System.out.println("Properties配置值：" + value);

// 读取YAML配置文件
Map<String, Object> yamlConfig = ConfigUtils.readYaml("config.yaml");
String yamlValue = (String) yamlConfig.get("key");
System.out.println("YAML配置值：" + yamlValue);

// 读取JSON配置文件
Map<String, Object> jsonConfig = ConfigUtils.readJson("config.json");
String jsonValue = (String) jsonConfig.get("key");
System.out.println("JSON配置值：" + jsonValue);

// 将配置映射到对象
AppConfig appConfig = ConfigUtils.mapToObject(yamlConfig, AppConfig.class);
System.out.println("配置对象：" + appConfig);
```

#### Freemarker模板

提供Freemarker模板的渲染功能，用于生成动态内容：

```java
// 获取默认配置
Configuration defaultConfig = FreemarkerUtils.getDefaultConfiguration();
System.out.println("默认编码：" + defaultConfig.getDefaultEncoding());

// 创建自定义配置
Properties properties = new Properties();
properties.setProperty("template_update_delay", "1000");
properties.setProperty("default_encoding", "UTF-8");
Configuration customConfig = FreemarkerUtils.createConfiguration(properties);

// 创建模板数据
Map<String, Object> data = new HashMap<>();
data.put("name", "张三");
data.put("age", 30);
data.put("city", "北京");

// 渲染字符串模板
String templateContent = "您好，${name}！您今年${age}岁，来自${city}。";
String result = FreemarkerUtils.renderTemplate(templateContent, data);
System.out.println("字符串模板渲染结果：" + result);

// 使用自定义配置渲染字符串模板
String customResult = FreemarkerUtils.renderTemplate(templateContent, data, customConfig);
System.out.println("使用自定义配置渲染结果：" + customResult);

// 渲染文件模板
String templatePath = "path/to/template.ftl";
String fileResult = FreemarkerUtils.renderFileTemplate(templatePath, data);
System.out.println("文件模板渲染结果：" + fileResult);

// 使用自定义配置渲染文件模板
String customFileResult = FreemarkerUtils.renderFileTemplate(templatePath, data, customConfig);
System.out.println("使用自定义配置渲染文件模板结果：" + customFileResult);

// 渲染字符串模板到文件
String outputPath = "path/to/output.txt";
FreemarkerUtils.renderTemplateToFile(templateContent, data, outputPath);
System.out.println("字符串模板渲染到文件成功");

// 渲染文件模板到文件
FreemarkerUtils.renderFileTemplateToFile(templatePath, data, outputPath);
System.out.println("文件模板渲染到文件成功");

// 渲染文件模板到输出流
ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
FreemarkerUtils.renderFileTemplateToStream(templatePath, data, outputStream);
String streamResult = outputStream.toString(FreemarkerUtils.DEFAULT_ENCODING);
System.out.println("文件模板渲染到输出流结果：" + streamResult);
```

#### ID生成

提供多种ID生成策略，包括UUID、雪花算法、时间戳等：

```java
// 生成UUID
String uuid = IdGenerator.uuid();
System.out.println("UUID：" + uuid);

// 生成简化版UUID（无连字符）
String simpleUuid = IdGenerator.simpleUuid();
System.out.println("简化版UUID：" + simpleUuid);

// 使用雪花算法生成ID
long snowflakeId = IdGenerator.snowflake();
System.out.println("雪花算法ID：" + snowflakeId);

// 生成基于时间戳的ID
String timestampId = IdGenerator.timestamp();
System.out.println("时间戳ID：" + timestampId);

// 生成带前缀的ID
String prefixedId = IdGenerator.prefixed("USER");
System.out.println("带前缀的ID：" + prefixedId);
```

#### JWT令牌

提供JWT（JSON Web Token）的生成和解析功能：

```java
// 生成JWT令牌
String secretKey = "your_secret_key";
Map<String, Object> claims = new HashMap<>();
claims.put("userId", 123);
claims.put("username", "张三");
claims.put("roles", Arrays.asList("admin", "user"));

String token = JwtUtils.generateToken(claims, secretKey, 3600); // 1小时有效期
System.out.println("生成的JWT令牌：" + token);

// 解析JWT令牌
Map<String, Object> parsedClaims = JwtUtils.parseToken(token, secretKey);
System.out.println("解析的用户ID：" + parsedClaims.get("userId"));
System.out.println("解析的用户名：" + parsedClaims.get("username"));

// 验证JWT令牌
boolean valid = JwtUtils.validateToken(token, secretKey);
System.out.println("令牌是否有效：" + valid);

// 获取令牌过期时间
Date expiration = JwtUtils.getExpiration(token, secretKey);
System.out.println("令牌过期时间：" + expiration);
```

#### 日志工具

提供日志相关的工具类，简化日志的使用：

```java
// 获取日志记录器
Logger logger = LogUtils.getLogger(MyClass.class);

// 记录不同级别的日志
logger.debug("调试信息");
logger.info("信息日志");
logger.warn("警告日志");
logger.error("错误日志");

// 带参数的日志
logger.info("用户{}登录成功，IP地址：{}", "张三", "192.168.1.1");

// 记录异常
try {
    // 业务逻辑
} catch (Exception e) {
    logger.error("操作失败", e);
}

// 使用@Slf4j注解（推荐）
// 在类上添加@Slf4j注解后，可直接使用log变量
// log.info("使用@Slf4j注解记录日志");
```

#### 邮件工具

提供邮件发送功能，支持简单邮件、HTML邮件和带附件的邮件：

```java
// 初始化邮件配置
MailConfig config = new MailConfig();
config.setHost("smtp.example.com");
config.setPort(587);
config.setUsername("your_email@example.com");
config.setPassword("your_password");
config.setFrom("your_email@example.com");

// 创建邮件发送器
MailSender sender = new MailSender(config);

// 发送简单邮件
MailMessage message = new MailMessage();
message.setTo(Arrays.asList("recipient@example.com"));
message.setSubject("测试邮件");
message.setText("这是一封测试邮件");
sender.send(message);
System.out.println("简单邮件发送成功");

// 发送HTML邮件
MailMessage htmlMessage = new MailMessage();
htmlMessage.setTo(Arrays.asList("recipient@example.com"));
htmlMessage.setSubject("HTML测试邮件");
htmlMessage.setHtml("<h1>测试邮件</h1><p>这是一封HTML格式的测试邮件</p>");
sender.send(htmlMessage);
System.out.println("HTML邮件发送成功");

// 发送带附件的邮件
MailMessage attachmentMessage = new MailMessage();
attachmentMessage.setTo(Arrays.asList("recipient@example.com"));
attachmentMessage.setSubject("带附件的测试邮件");
attachmentMessage.setText("这是一封带附件的测试邮件");
attachmentMessage.addAttachment("test.txt", new File("test.txt"));
sender.send(attachmentMessage);
System.out.println("带附件的邮件发送成功");
```

#### URL处理

提供URL相关的工具类，用于URL的解析、构建和处理：

```java
// URL编码
String original = "https://example.com/path?name=张三&age=25";
String encoded = UrlUtils.encode(original);
System.out.println("编码后的URL：" + encoded);

// URL解码
String decoded = UrlUtils.decode(encoded);
System.out.println("解码后的URL：" + decoded);

// 构建URL
UrlBuilder builder = new UrlBuilder("https://example.com");
builder.addPath("api")
       .addPath("users")
       .addParam("page", "1")
       .addParam("size", "10");
String builtUrl = builder.build();
System.out.println("构建的URL：" + builtUrl);

// 解析URL
UrlParser parser = new UrlParser("https://example.com/api/users?page=1&size=10");
System.out.println("协议：" + parser.getScheme());
System.out.println("主机：" + parser.getHost());
System.out.println("路径：" + parser.getPath());
System.out.println("页面参数：" + parser.getParam("page"));

// 获取URL中的文件扩展名
String extension = UrlUtils.getFileExtension("https://example.com/image.jpg");
System.out.println("文件扩展名：" + extension);
```

### 七牛云对象存储工具

#### 初始化配置

```java
// 初始化七牛云配置
QiniuConfig config = new QiniuConfig();
config.setAccessKey("your_access_key");
config.setSecretKey("your_secret_key");
config.setBucket("your_bucket");
config.setDomain("your_domain");
config.setZone(QiniuConfig.Zone.HUADONG); // 设置存储区域

// 初始化七牛云工具
QiniuUtils qiniuUtils = new QiniuUtils(config);
```

#### 文件上传

```java
// 从本地文件上传
String localFilePath = "D:/upload/test.jpg";
String key = "test.jpg";
String url = qiniuUtils.upload(localFilePath, key);
System.out.println("上传成功，访问地址：" + url);

// 从字节数组上传
byte[] data = "Hello Qiniu".getBytes();
String byteKey = "hello.txt";
String byteUrl = qiniuUtils.upload(data, byteKey);
System.out.println("字节数组上传成功，访问地址：" + byteUrl);

// 从输入流上传
try (InputStream inputStream = new FileInputStream("D:/upload/test.jpg")) {
    String streamKey = "stream.jpg";
    String streamUrl = qiniuUtils.upload(inputStream, streamKey);
    System.out.println("输入流上传成功，访问地址：" + streamUrl);
} catch (Exception e) {
    e.printStackTrace();
}
```

#### 文件下载

```java
// 下载文件
String key = "test.jpg";
String savePath = "D:/downloads/test.jpg";
qiniuUtils.download(key, savePath);
System.out.println("文件下载成功");
```

#### 文件删除

```java
// 删除文件
String key = "test.jpg";
boolean success = qiniuUtils.delete(key);
System.out.println("文件删除" + (success ? "成功" : "失败"));
```

#### 文件重命名

```java
// 文件重命名
String oldKey = "test.jpg";
String newKey = "new_test.jpg";
boolean success = qiniuUtils.rename(oldKey, newKey);
System.out.println("文件重命名" + (success ? "成功" : "失败"));
```

### 加密解密工具

#### AES加解密

```java
// 生成密钥
String key = AESUtil.generateKey();
System.out.println("生成的密钥：" + key);

// 加密
String plaintext = "Hello AES";
String ciphertext = AESUtil.encrypt(plaintext, key);
System.out.println("加密后：" + ciphertext);

// 解密
String decrypted = AESUtil.decrypt(ciphertext, key);
System.out.println("解密后：" + decrypted);
```

#### RSA加解密

```java
// 生成密钥对
RSAUtil.KeyPair keyPair = RSAUtil.generateKeyPair();
System.out.println("公钥：" + keyPair.getPublicKey());
System.out.println("私钥：" + keyPair.getPrivateKey());

// 加密
String plaintext = "Hello RSA";
String ciphertext = RSAUtil.encrypt(plaintext, keyPair.getPublicKey());
System.out.println("加密后：" + ciphertext);

// 解密
String decrypted = RSAUtil.decrypt(ciphertext, keyPair.getPrivateKey());
System.out.println("解密后：" + decrypted);

// 签名
String signature = RSAUtil.sign(plaintext, keyPair.getPrivateKey());
System.out.println("签名：" + signature);

// 验签
boolean verified = RSAUtil.verify(plaintext, signature, keyPair.getPublicKey());
System.out.println("验签" + (verified ? "成功" : "失败"));
```

#### 摘要算法

```java
// MD5
String md5 = DigestUtil.md5("Hello MD5");
System.out.println("MD5：" + md5);

// SHA-1
String sha1 = DigestUtil.sha1("Hello SHA1");
System.out.println("SHA-1：" + sha1);

// SHA-256
String sha256 = DigestUtil.sha256("Hello SHA256");
System.out.println("SHA-256：" + sha256);

// SHA-512
String sha512 = DigestUtil.sha512("Hello SHA512");
System.out.println("SHA-512：" + sha512);
```

### 系统工具类

#### Hosts文件管理

```java
// 读取Hosts文件
List<String> hosts = HostsFileManager.readHosts();
System.out.println("Hosts文件内容：");
for (String line : hosts) {
    System.out.println(line);
}

// 添加Hosts条目
boolean added = HostsFileManager.addHost("127.0.0.1", "localhost");
System.out.println("添加Hosts条目" + (added ? "成功" : "失败"));

// 删除Hosts条目
boolean removed = HostsFileManager.removeHost("127.0.0.1", "localhost");
System.out.println("删除Hosts条目" + (removed ? "成功" : "失败"));

// 备份Hosts文件
HostsFileManager.backupHosts();
System.out.println("Hosts文件备份成功");
```

#### DNS解析工具

```java
// DNS解析
List<String> ips = DnsResolver.resolve("www.example.com");
System.out.println("DNS解析结果：");
for (String ip : ips) {
    System.out.println(ip);
}

// DNS over HTTPS查询
List<String> dohIps = DoHQuery.query("www.example.com");
System.out.println("DoH查询结果：");
for (String ip : dohIps) {
    System.out.println(ip);
}
```

#### 进程管理

```java
// 获取进程管理器
ProcessManager processManager = ProcessManagerFactory.getProcessManager();

// 启动进程
Process process = processManager.startProcess("notepad.exe");
System.out.println("进程启动成功，PID：" + processManager.getProcessId(process));

// 检查进程是否运行
boolean isRunning = processManager.isProcessRunning(process);
System.out.println("进程是否运行：" + isRunning);

// 终止进程
processManager.stopProcess(process);
System.out.println("进程终止成功");
```

### MySQL工具

提供MySQL数据库操作的便捷封装，支持连接池管理、SQL执行和查询功能：

```java
// 方式1：从默认配置文件初始化
MysqlUtils.init();

// 方式2：从指定配置文件初始化
MysqlUtils.init("mysql.properties");

// 方式3：使用配置对象初始化
MysqlConfig config = new MysqlConfig();
config.setUrl("jdbc:mysql://localhost:3306/test");
config.setUser("root");
config.setPass("password");
config.setShowSql(true);
config.setFormatSql(true);
config.setShowParams(true);
MysqlUtils.init(config);

// 执行更新操作
int affectedRows = MysqlUtils.update("INSERT INTO users(name, age) VALUES (?, ?)", "张三", 25);
System.out.println("影响行数：" + affectedRows);

// 执行查询操作
List<Map<String, Object>> users = MysqlUtils.selectList("SELECT * FROM users WHERE age > ?", 18);
for (Map<String, Object> user : users) {
    System.out.println("用户ID: " + user.get("id") + ", 姓名: " + user.get("name"));
}

// 查询单条记录
Map<String, Object> user = MysqlUtils.selectOne("SELECT * FROM users WHERE id = ?", 1);
if (user != null) {
    System.out.println(user);
}

// 从文件读取SQL并执行
List<Map<String, Object>> result = MysqlUtils.selectListFromFile("query.sql");

// 从资源文件读取SQL并执行
List<Map<String, Object>> resourceResult = MysqlUtils.selectListFromResource("sql/query.sql");

// 关闭连接池
MysqlUtils.shutdown();
```

### 图片处理工具

提供图片压缩和缩放功能：

```java
// 压缩图片（保持原尺寸，默认质量0.8）
boolean success = ImageUtils.compressImage("input.jpg", "output.jpg");

// 指定压缩质量
boolean success = ImageUtils.compressImage("input.jpg", "output.jpg", 0.7f);

// 指定最大宽度（等比例缩放）
boolean success = ImageUtils.compressImage("input.jpg", "output.jpg", 0.8f, 1920);

// 指定最大宽度和高度
boolean success = ImageUtils.compressImage("input.jpg", "output.jpg", 0.8f, 1920, 1080);

// 压缩到指定大小（KB）
boolean success = ImageUtils.compressImageToSize("input.jpg", "output.jpg", 500); // 最大500KB
```

### 数学计算工具

提供 BigDecimal 数学计算工具，避免浮点精度问题：

```java
// BigDecimal 运算
BigDecimal a = new BigDecimal("10.5");
BigDecimal b = new BigDecimal("3.2");

// 加法
BigDecimal sum = BigDecimalMath.add(a, b);

// 减法
BigDecimal diff = BigDecimalMath.subtract(a, b);

// 乘法
BigDecimal product = BigDecimalMath.multiply(a, b);

// 除法（默认精度10位）
BigDecimal quotient = BigDecimalMath.divide(a, b);

// 除法（指定精度）
BigDecimal quotient = BigDecimalMath.divide(a, b, 4);

// 比较运算
boolean greater = BigDecimalMath.greaterThan(a, b);
boolean less = BigDecimalMath.lessThan(a, b);
boolean equal = BigDecimalMath.equals(a, b);

// 四舍五入
BigDecimal rounded = BigDecimalMath.round(a, 2);

// 最大值/最小值
BigDecimal max = BigDecimalMath.max(a, b);
BigDecimal min = BigDecimalMath.min(a, b);

// 类型转换
BigDecimal bd = BigDecimalMath.toBigDecimal("123.45");
int intValue = BigDecimalMath.toInt(bd);
double doubleValue = BigDecimalMath.toDouble(bd);
```

### ZIP压缩工具

提供文件和目录的压缩与解压功能：

```java
// 压缩单个文件
boolean success = ZipUtils.zipFile("file.txt", "file.zip");

// 压缩目录
boolean success = ZipUtils.zipDirectory("documents/", "documents.zip");

// 压缩多个文件或目录
String[] sources = {"file1.txt", "file2.txt", "images/"};
boolean success = ZipUtils.zipFiles(sources, "archive.zip");

// 解压ZIP文件
boolean success = ZipUtils.unzip("archive.zip", "dest/");

// 指定字符集（解决中文乱码问题）
boolean success = ZipUtils.zipFile("file.txt", "file.zip", StandardCharsets.UTF_8);
boolean success = ZipUtils.unzip("archive.zip", "dest/", StandardCharsets.UTF_8);
```

### 许可证管理

#### 硬件信息获取

```java
// 获取硬件信息
String hardwareId = HardwareUtils.getHardwareId();
System.out.println("硬件标识：" + hardwareId);

// 获取CPU ID
String cpuId = HardwareUtils.getCpuId();
System.out.println("CPU ID：" + cpuId);

// 获取硬盘ID
String diskId = HardwareUtils.getDiskId();
System.out.println("硬盘ID：" + diskId);

// 获取MAC地址
String macAddress = HardwareUtils.getMacAddress();
System.out.println("MAC地址：" + macAddress);
```

#### 许可证生成与验证

```java
// 生成许可证
String hardwareId = HardwareUtils.getHardwareId();
String license = LicenseUtils.generateLicense(hardwareId, 365); // 365天有效期
System.out.println("生成的许可证：" + license);

// 验证许可证
LicenseInfo licenseInfo = LicenseUtils.verifyLicense(license, hardwareId);
if (licenseInfo.isValid()) {
    System.out.println("许可证有效");
    System.out.println("有效期至：" + licenseInfo.getExpiryDate());
} else {
    System.out.println("许可证无效：" + licenseInfo.getErrorMessage());
}
```

### API响应封装

#### 统一响应结果

```java
// 成功响应
ApiResponse<String> successResponse = ApiResponse.success("操作成功");
System.out.println("成功响应：" + successResponse);

// 失败响应
ApiResponse<String> failResponse = ApiResponse.fail(ApiCode.INTERNAL_SERVER_ERROR, "操作失败");
System.out.println("失败响应：" + failResponse);

// 带数据的响应
User user = new User(1, "张三", 25, "zhangsan@example.com");
ApiResponse<User> dataResponse = ApiResponse.success(user);
System.out.println("带数据的响应：" + dataResponse);
```

#### 分页响应

```java
// 分页响应
List<User> userList = new ArrayList<>();
userList.add(new User(1, "张三", 25, "zhangsan@example.com"));
userList.add(new User(2, "李四", 30, "lisi@example.com"));

PageResponse<User> pageResponse = PageResponse.success(userList, 1, 10, 2);
System.out.println("分页响应：" + pageResponse);
System.out.println("总记录数：" + pageResponse.getTotal());
System.out.println("每页记录数：" + pageResponse.getSize());
System.out.println("当前页码：" + pageResponse.getCurrent());
System.out.println("总页数：" + pageResponse.getPages());
System.out.println("数据列表：" + pageResponse.getRecords());
```

## 项目结构

### 核心模块

- **地理编码服务**：`src/main/java/io/github/jukejuke/map/`
  - 高德地图：`amap/` 目录
  - 天地图：`tianditu/` 目录
  - 坐标转换工具：`util/` 目录

- **通用工具类**：`src/main/java/io/github/jukejuke/tool/`
  - 注解工具：`annotation/` 目录
  - Bean转换工具：`bean/` 目录
  - 配置文件处理：`config/` 目录
  - 加密解密工具：`crypto/` 目录
  - 日期时间处理：`date/` 目录
  - DNS解析工具：`dns/` 目录
  - Excel工具：`excel/` 目录
  - 进程管理：`exec/` 目录
  - 文件操作：`file/` 目录
  - Freemarker模板：`freemarker/` 目录
  - HTTP请求：`http/` 目录
  - ID生成：`id/` 目录
  - JWT令牌：`jwt/` 目录
  - 许可证管理：`license/` 目录
  - 日志工具：`log/` 目录
  - 邮件工具：`mail/` 目录
  - 响应封装：`response/` 目录
  - 字符串处理：`string/` 目录
  - URL处理：`url/` 目录
  - 图片处理：`image/` 目录
  - 数学计算：`math/` 目录
  - ZIP压缩：`zip/` 目录

- **七牛云对象存储**：`src/main/java/io/github/jukejuke/qiniu/`

- **API响应封装**：`src/main/java/io/github/jukejuke/api/`

- **MySQL工具**：`src/main/java/io/github/jukejuke/tool/mysql/`

- **图片处理**：`src/main/java/io/github/jukejuke/tool/image/`

- **数学计算**：`src/main/java/io/github/jukejuke/tool/math/`

- **ZIP压缩**：`src/main/java/io/github/jukejuke/tool/zip/`

### 测试模块

- **测试代码**：`src/test/java/io/github/jukejuke/`
  - 包含各个模块的测试用例和示例代码

## 常见问题与解决方案

### 地理编码服务

**问题**：调用地理编码服务时返回错误信息

**解决方案**：
1. 检查API密钥是否正确
2. 检查网络连接是否正常
3. 检查请求参数是否符合API要求
4. 查看API文档，了解错误码含义

### Excel工具

**问题**：导出大量数据时内存溢出

**解决方案**：使用流式导出方法 `exportWithAnnotationStreaming` 或 `exportWithStream`，这些方法使用SXSSFWorkbook，会将数据写入临时文件，避免内存溢出。

### HTTP工具

**问题**：HTTP请求超时

**解决方案**：
1. 检查网络连接是否正常
2. 检查目标服务器是否可访问
3. 考虑增加超时时间（目前默认15秒）

### 七牛云工具

**问题**：文件上传失败

**解决方案**：
1. 检查七牛云配置是否正确（Access Key、Secret Key、Bucket等）
2. 检查网络连接是否正常
3. 检查文件是否存在且可读取
4. 查看七牛云文档，了解错误码含义

## 总结

JK Tool 是一个功能丰富的 Java 工具库，提供了地理编码服务、坐标转换、通用工具类、七牛云对象存储工具、加密解密工具、系统工具类和API响应封装等功能。该项目设计简洁，使用方便，适用于各种 Java 应用场景。

通过本使用文档，您应该已经了解了 JK Tool 的主要功能和使用方法。如果您在使用过程中遇到任何问题，请参考常见问题与解决方案部分，或查看项目的测试代码和示例代码。

希望 JK Tool 能够为您的 Java 项目开发提供帮助！

## 许可证

本项目遵循 Apache 2.0 许可证。有关详细信息，请参阅 [LICENSE](LICENSE) 文件。

## 贡献

欢迎为本项目贡献代码。请遵循以下步骤：

1. Fork 本项目
2. 创建新分支
3. 提交 Pull Request

## 联系方式

如果您有任何问题或建议，请通过以下方式联系我们：

- GitHub：[https://github.com/jukejuke/jk-tool](https://github.com/jukejuke/jk-tool)
