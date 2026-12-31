# JK Tool

JK Tool 是一个基于 Java 的工具库，提供地理编码服务、坐标转换、企业微信 API、通用工具类、七牛云对象存储工具、加密解密工具、系统工具类、数据库操作和 API 响应封装等功能。该项目适用于需要集成各种工具功能的 Java 应用程序。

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
    <version>0.0.9</version>
</dependency>
```

#### Gradle

```gradle
implementation 'io.github.jukejuke:jk-tool:0.0.9'
```

#### 直接下载

点击以下链接，下载 `jk-tool-X.X.X.jar` 即可：

- [Maven中央库](https://repo1.maven.org/maven2/io/github/jukejuke/jk-tool/0.0.9/)

### 可选依赖说明

核心依赖（`okhttp`、`fastjson2`、`nimbus-jose-jwt`、`lombok`）会随本库自动引入。以下功能依赖 `provided` 作用域的三方库，使用对应模块前需由使用方自行引入：

| 功能 | 依赖 |
| --- | --- |
| Excel 导入导出 | `org.apache.poi:poi`、`org.apache.poi:poi-ooxml` |
| Freemarker 模板 | `org.freemarker:freemarker` |
| 邮件收发 | `javax.mail:javax.mail-api`、`com.sun.mail:javax.mail` |
| 七牛云对象存储 | `com.qiniu:qiniu-java-sdk` |
| MySQL / 数据库 | `mysql:mysql-connector-java`、`com.zaxxer:HikariCP` |
| DNS 解析（dnsjava） | `dnsjava:dnsjava` |
| 日志输出 | `org.slf4j:slf4j-api` 及具体日志实现 |

## 核心功能模块

### 地理编码服务

#### 高德地图服务

> 高德接口响应中的 `status` 为字符串，`"1"` 表示成功。

##### 反地理编码

将经纬度转换为结构化地址信息：

```java
// 初始化反地理编码器
AmapRegeoCoder amapRegeoCoder = new AmapRegeoCoder.Builder("your_api_key").build();

// 执行反地理编码
AmapRegeoCoder.AmapResponse response = amapRegeoCoder.reverseGeocode(116.397428, 39.90923);

// 解析响应结果
if ("1".equals(response.getStatus())) {
    AmapRegeoCoder.AmapResponse.Regeocode regeocode = response.getRegeocode();
    System.out.println("格式化地址：" + regeocode.getFormattedAddress());

    AmapRegeoCoder.AmapResponse.AddressComponent component = regeocode.getAddressComponent();
    System.out.println("省份：" + component.getProvince());
    System.out.println("城市：" + component.getCity());
    System.out.println("区县：" + component.getDistrict());
    System.out.println("乡镇街道：" + component.getTownship());

    if (component.getStreetNumber() != null) {
        System.out.println("门牌号：" + component.getStreetNumber().getNumber());
        System.out.println("街道：" + component.getStreetNumber().getStreet());
    }
}
```

##### 地理编码

将地址信息转换为经纬度：

```java
// 初始化地理编码器
AmapGeoCoder amapGeoCoder = new AmapGeoCoder.Builder("your_api_key").build();

// 执行地理编码（可指定城市）
AmapGeoCoder.AmapGeoResponse response = amapGeoCoder.geoCode("北京市", "北京");

// 解析响应结果
if ("1".equals(response.getStatus()) && response.getGeocodes() != null && !response.getGeocodes().isEmpty()) {
    AmapGeoCoder.AmapGeoResponse.Geocode geocode = response.getGeocodes().get(0);
    String[] location = geocode.getLocation().split(",");
    System.out.println("经度：" + location[0]);
    System.out.println("纬度：" + location[1]);
    System.out.println("格式化地址：" + geocode.getFormatted_address());
}
```

##### 区域查询

根据关键字查询区域信息：

```java
// 初始化区域查询器
AmapDistrictQuery districtQuery = new AmapDistrictQuery.Builder("your_api_key").build();

// 执行区域查询
AmapDistrictQuery.DistrictResponse response = districtQuery.query("北京市");

// 解析响应结果
if ("1".equals(response.getStatus()) && response.getDistricts() != null) {
    for (AmapDistrictQuery.DistrictResponse.District district : response.getDistricts()) {
        System.out.println("区域名称：" + district.getName());
        System.out.println("区域编码：" + district.getAdCode());
        System.out.println("中心点：" + district.getCenter());
    }
}
```

##### 坐标转换

通过高德 API 进行坐标转换：

```java
// 初始化坐标转换器
AmapCoordinateConverter converter = new AmapCoordinateConverter.Builder("your_api_key").build();

// 执行坐标转换（源坐标系可选 GPS、MAPBAR、BAIDU、AUTONAVI）
AmapCoordinateConverter.AmapCoordinateResponse response =
        converter.convert("116.397428,39.90923", AmapCoordinateConverter.CoordinateSystem.GPS);

// 解析响应结果
if ("1".equals(response.getStatus())) {
    System.out.println("转换后坐标：" + response.getLocations());
}
```

##### POI 搜索

支持关键字搜索、周边搜索、多边形搜索和 ID 查询：

```java
// 初始化 POI 搜索器
AmapPoiSearcher poiSearcher = new AmapPoiSearcher.Builder("your_api_key").build();

// 关键字搜索：keywords、types（可为 null）、region
AmapPoiSearcher.AmapPoiResponse response = poiSearcher.searchPoi("餐饮", null, "北京");

// 周边搜索：location 格式为 "经度,纬度"，radius 单位为米
// AmapPoiSearcher.AmapPoiResponse around = poiSearcher.searchAround("116.397428,39.90923", 1000, "餐饮");

// 解析响应结果
if ("1".equals(response.getStatus()) && response.getPois() != null) {
    for (AmapPoiSearcher.AmapPoiResponse.Poi poi : response.getPois()) {
        System.out.println("名称：" + poi.getName());
        System.out.println("地址：" + poi.getAddress());
        System.out.println("经纬度：" + poi.getLocation());
        System.out.println("电话：" + poi.getTel());
    }
}
```

#### 天地图服务

> 天地图接口响应中的 `status` 为字符串，`"0"` 表示成功。

##### 地理编码与反地理编码

```java
// 初始化天地图地理编码器
TiandituGeocoder tiandituGeocoder = new TiandituGeocoder.Builder("your_api_key").build();

// 执行正向地理编码
TiandituGeocoder.GeocodeResponse geoResponse = tiandituGeocoder.geocode("北京市");
if ("0".equals(geoResponse.getStatus()) && geoResponse.getLocation() != null) {
    System.out.println("经度：" + geoResponse.getLocation().getLon());
    System.out.println("纬度：" + geoResponse.getLocation().getLat());
}

// 执行反地理编码
TiandituGeocoder.TiandituResponse response = tiandituGeocoder.reverseGeocode(116.397428, 39.90923);
if ("0".equals(response.getStatus()) && response.getResult() != null) {
    System.out.println("格式化地址：" + response.getResult().getFormatted_address());
    TiandituGeocoder.TiandituResponse.AddressComponent component =
            response.getResult().getAddressComponent();
    System.out.println("省份：" + component.getProvince());
    System.out.println("城市：" + component.getCity());
    System.out.println("区县：" + component.getCounty());
}
```

##### 行政区域查询

```java
// 初始化行政区域查询器
TiandituAdministrative administrative = new TiandituAdministrative.Builder("your_api_key").build();

// 执行行政区域查询（默认 childLevel=0，extensions=true）
TiandituAdministrative.TiandituAdministrativeResponse response = administrative.queryAdministrative("北京市");

// 解析响应结果
if (response.getStatus() == 0 && response.getData() != null && response.getData().getDistrict() != null) {
    for (TiandituAdministrative.TiandituAdministrativeResponse.District district
            : response.getData().getDistrict()) {
        System.out.println("名称：" + district.getName());
        System.out.println("级别：" + district.getLevel());
        System.out.println("编码：" + district.getGb());
    }
}
```

### 本地坐标转换

本地坐标转换，支持 WGS-84、GCJ-02、BD-09 坐标系之间的转换：

```java
// 创建坐标点
CoordinateConverter.Point wgs84Point = new CoordinateConverter.Point(116.397428, 39.90923); // 北京天安门

// WGS-84 转 GCJ-02
CoordinateConverter.Point gcj02Point = CoordinateConverter.wgs84ToGcj02(wgs84Point);

// GCJ-02 转 BD-09
CoordinateConverter.Point bd09Point = CoordinateConverter.gcj02ToBd09(gcj02Point);

// BD-09 转 GCJ-02
CoordinateConverter.Point backToGcj02 = CoordinateConverter.bd09ToGcj02(bd09Point);

// GCJ-02 转 WGS-84
CoordinateConverter.Point backToWgs84 = CoordinateConverter.gcj02ToWgs84(backToGcj02);

// 也支持直接互转
CoordinateConverter.Point bd09 = CoordinateConverter.wgs84ToBd09(wgs84Point);
CoordinateConverter.Point wgs84 = CoordinateConverter.bd09ToWgs84(bd09);
```

### 企业微信 API

企业微信接口封装位于 `io.github.jukejuke.wecom` 包，基于 OkHttp 实现，默认访问企业微信官方地址 `https://qyapi.weixin.qq.com`。所有接口出错时抛出中文信息的 `IOException`。

#### 获取 access_token

```java
WeComAccessTokenApi accessTokenApi = new WeComAccessTokenApi();
WeComAccessTokenApi.AccessTokenResponse tokenResponse =
        accessTokenApi.getAccessToken("your_corp_id", "your_corp_secret");

if (tokenResponse.getErrcode() == null || tokenResponse.getErrcode() == 0) {
    String accessToken = tokenResponse.getAccessToken();
    System.out.println("access_token：" + accessToken + "，有效期：" + tokenResponse.getExpiresIn() + "秒");
}
```

#### 获取客服账号列表

```java
WeComKfAccountApi accountApi = new WeComKfAccountApi();
WeComKfAccountApi.AccountListResponse accountResponse = accountApi.listAccounts(accessToken, 0, 100);

if (accountResponse.getAccountList() != null) {
    for (WeComKfAccountApi.Account account : accountResponse.getAccountList()) {
        System.out.println("客服账号：" + account.getOpenKfid() + "，名称：" + account.getName());
    }
}
```

#### 读取客服消息

```java
WeComKfMessageApi messageApi = new WeComKfMessageApi();

// 默认拉取 1000 条，语音格式为 Amr
WeComKfMessageApi.SyncMsgResponse syncResponse = messageApi.syncMessages(accessToken, openKfid);

if (syncResponse.getMsgList() != null) {
    for (WeComKfMessageApi.Message message : syncResponse.getMsgList()) {
        System.out.println("消息ID：" + message.getMsgid()
                + "，类型：" + message.getMsgType()
                + "，客户：" + message.getExternalUserid());
        if ("text".equals(message.getMsgType()) && message.getText() != null) {
            System.out.println("内容：" + message.getText().getContent());
        }
    }
}

// 带游标继续拉取：cursor、token、limit（1~1000）、voiceFormat（0-Amr，1-Silk）
// messageApi.syncMessages(accessToken, openKfid, syncResponse.getNextCursor(), null, 1000, 0);
```

#### 发送客服消息

```java
WeComKfMessageApi messageApi = new WeComKfMessageApi();

WeComKfMessageApi.SendMsgRequest request = new WeComKfMessageApi.SendMsgRequest();
request.setTouser(externalUserid);
request.setOpenKfid(openKfid);
request.setMsgType("text");

WeComKfMessageApi.SendText text = new WeComKfMessageApi.SendText();
text.setContent("您好，请问有什么可以帮您？");
request.setText(text);

WeComKfMessageApi.SendMsgResponse sendResponse = messageApi.sendMessage(accessToken, request);
System.out.println("发送结果：" + sendResponse.getErrcode() + "，消息ID：" + sendResponse.getMsgid());
```

支持的消息类型包括 `text`、`image`、`voice`、`video`、`file`、`link`、`miniprogram`、`msgmenu`、`location`、`ca_link`，分别对应 `SendText`、`SendImage`、`SendVoice`、`SendVideo`、`SendFile`、`SendLink`、`SendMiniprogram`、`SendMsgMenu`、`SendLocation`、`SendCaLink`。

#### 获取会话状态

```java
WeComKfServiceStateApi stateApi = new WeComKfServiceStateApi();
WeComKfServiceStateApi.ServiceStateResponse stateResponse =
        stateApi.getServiceState(accessToken, openKfid, externalUserid);

System.out.println("会话状态：" + stateResponse.getServiceState()
        + "，接待人员：" + stateResponse.getServicerUserid());
```

### 通用工具类

#### Excel 工具

> 需要自行引入 POI 依赖（`poi`、`poi-ooxml`）。

##### 基本导出

```java
// 准备数据
List<User> userList = new ArrayList<>();
userList.add(new User(1, "张三", 25, "zhangsan@example.com"));
userList.add(new User(2, "李四", 30, "lisi@example.com"));

// 定义表头：字段名 -> 列名
Map<String, String> headers = new HashMap<>();
headers.put("id", "ID");
headers.put("name", "姓名");
headers.put("age", "年龄");
headers.put("email", "邮箱");

// 导出 Excel
try (FileOutputStream fos = new FileOutputStream("users.xlsx")) {
    ExcelUtils.export(userList, headers, "用户列表", fos);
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

    // 构造方法、getter 和 setter
}
```

然后，使用注解导出：

```java
try (FileOutputStream fos = new FileOutputStream("users_annotation.xlsx")) {
    ExcelUtils.exportWithAnnotation(userList, "用户列表", fos);
} catch (Exception e) {
    e.printStackTrace();
}
```

##### 流式导出

适用于处理大型数据集，避免内存溢出：

```java
try (FileOutputStream fos = new FileOutputStream("users_streaming.xlsx")) {
    ExcelUtils.exportWithAnnotationStreaming(userList, "用户列表", fos);
} catch (Exception e) {
    e.printStackTrace();
}
```

##### 流式数据获取导出

通过 `Supplier` 接口逐条获取数据并导出，`Supplier` 返回 `null` 表示数据结束：

```java
AtomicInteger counter = new AtomicInteger(0);
Supplier<User> dataSupplier = () -> {
    int id = counter.incrementAndGet();
    if (id > 10000) {
        return null; // 数据结束
    }
    return new User(id, "用户" + id, 20 + id % 30, "user" + id + "@example.com");
};

try (FileOutputStream fos = new FileOutputStream("users_supplier.xlsx")) {
    ExcelUtils.exportWithStream(fos, dataSupplier);
} catch (Exception e) {
    e.printStackTrace();
}
```

##### 导入功能

```java
try (FileInputStream fis = new FileInputStream("users.xlsx")) {
    List<User> userList = ExcelUtils.importFromExcel(fis, User.class);
    System.out.println("共导入 " + userList.size() + " 条数据");
} catch (Exception e) {
    e.printStackTrace();
}
```

##### 流式导入

通过 `Consumer` 接口逐条处理 Excel 数据：

```java
List<User> importedUsers = new ArrayList<>();
Consumer<User> consumer = user -> importedUsers.add(user);

try (FileInputStream fis = new FileInputStream("users.xlsx")) {
    ExcelUtils.importWithStream(fis, User.class, consumer);
    System.out.println("共处理 " + importedUsers.size() + " 条数据");
} catch (Exception e) {
    e.printStackTrace();
}
```

#### HTTP 工具

```java
// 发送 GET 请求（无参数）
String response = HttpUtil.get("https://api.example.com/users");

// 发送 GET 请求（带参数）
Map<String, Object> params = new HashMap<>();
params.put("page", 1);
params.put("size", 10);
String responseWithParams = HttpUtil.get("https://api.example.com/users", params);

// 发送 GET 请求（带参数，自定义响应字符集）
String responseWithCharset = HttpUtil.get("https://api.example.com/users", params, "GBK");

// 发送 POST 表单请求
Map<String, Object> postParams = new HashMap<>();
postParams.put("name", "张三");
postParams.put("age", 25);
String postResponse = HttpUtil.post("https://api.example.com/users", postParams);

// 发送 POST JSON 请求
String json = "{\"name\": \"张三\", \"age\": 25}";
String jsonResponse = HttpUtil.postJson("https://api.example.com/users", json);
```

#### 字符串工具

```java
// 判空
boolean empty = StringUtils.isEmpty("test");
boolean blank = StringUtils.isBlank("test");

// 分割与连接
String[] parts = StringUtils.split("a,b,c", ",");
String joined = StringUtils.join(Arrays.asList("a", "b", "c"), ",");

// 替换、去空白
String replaced = StringUtils.replace("Hello World", "World", "Java");
String noSpace = StringUtils.removeWhitespace("a b c");

// 类型判断与转换
boolean numeric = StringUtils.isNumeric("12345");
boolean number = StringUtils.isNumber("12.34");
String capitalized = StringUtils.capitalize("hello");

// 列表与字符串互转
List<String> list = StringUtils.splitToList("a,b,c", ",");
List<Integer> intList = StringUtils.stringToIntegerList("1,2,3", ",");
String text = StringUtils.listToString(list, ",");
```

#### 日期时间工具

`DateUtils` 面向 `LocalDate` / `LocalDateTime`，`DateUtil` 面向 `java.util.Date`：

```java
// LocalDateTime / LocalDate
LocalDateTime now = DateUtils.now();
String formatted = DateUtils.format(now, DateUtils.FORMAT_DATETIME);
LocalDate today = DateUtils.today();
LocalDate nextDay = DateUtils.addDays(today, 1);
long days = DateUtils.daysBetween(today, nextDay);
LocalDateTime endOfDay = DateUtils.endOfDay(today);

// java.util.Date
Date nowDate = new Date();
String dateText = DateUtil.format(nowDate, DateUtil.FORMAT_DATETIME);
Date parsed = DateUtil.parse("2023-01-01 12:00:00", DateUtil.FORMAT_DATETIME);
Date nextDayDate = DateUtil.addDays(nowDate, 1);
Date lastMonthDate = DateUtil.addMonths(nowDate, -1);
long diffDays = DateUtil.daysBetween(nowDate, nextDayDate);

// 获取互联网标准时间
Date internetTime = InternetTimeUtils.getInternetTime();
String internetText = InternetTimeUtils.getFormattedInternetTime("yyyy-MM-dd HH:mm:ss");
```

#### 文件工具

```java
// 目录与文件读写
FileUtils.mkdirs("D:/test");
FileUtils.writeFile("D:/test/test.txt", "Hello World");
String content = FileUtils.readFile("D:/test/test.txt");
boolean exists = FileUtils.exists("D:/test/test.txt");

// 列出目录下的文件（第二个参数为是否递归）
List<String> files = FileUtils.listFiles("D:/test", true);

// 下载文件到指定目录，返回保存后的文件路径（失败返回 null）
String savePath = DownloadUtil.download("https://example.com/file.zip", "D:/downloads");

// 直接下载为字节数组
byte[] data = SimpleDownloadUtil.downloadAsByteArray("https://example.com/file.zip");
```

#### 注解工具

```java
// 获取类上的指定注解
MyAnnotation annotation = AnnotationUtils.getClassAnnotation(MyClass.class, MyAnnotation.class);

// 获取方法上的指定注解
Method method = MyClass.class.getMethod("method");
MyAnnotation methodAnnotation = AnnotationUtils.getMethodAnnotation(method, MyAnnotation.class);

// 获取字段上的指定注解
Field field = MyClass.class.getDeclaredField("name");
MyAnnotation fieldAnnotation = AnnotationUtils.getFieldAnnotation(field, MyAnnotation.class);

// 批量获取标注了指定注解的方法 / 字段
List<Method> methods = AnnotationUtils.getMethodsWithAnnotation(MyClass.class, MyAnnotation.class);
List<Field> fields = AnnotationUtils.getFieldsWithAnnotation(MyClass.class, MyAnnotation.class);
```

#### Bean 转换工具

`BeanConvertUtils` 提供 Entity / DTO / VO 之间的转换，`BeanUtils` 提供 Bean 与 Map 的互转：

```java
// Entity -> VO
TargetBean target = BeanConvertUtils.entityToVO(source, TargetBean.class);

// 批量转换
List<TargetBean> targetList = BeanConvertUtils.entityListToVOList(sourceList, TargetBean.class);

// 其他方向：voToEntity、dtoToEntity、entityToDTO、dtoToVO、voToDTO 及其 List 版本

// Bean 与 Map 互转
Map<String, Object> map = BeanUtils.beanToMap(source);
TargetBean bean = BeanUtils.mapToBean(map, TargetBean.class);

// 按属性名复制
TargetBean copied = BeanUtils.copyBean(source, TargetBean.class);
```

#### 配置文件处理

`PropertiesUtils` 提供 Properties 的加载、保存和类型读取：

```java
// 从 classpath 读取
Properties props = PropertiesUtils.loadFromClassPath("config.properties");

// 从文件系统读取
Properties fileProps = PropertiesUtils.loadFromFileSystem("D:/config.properties");

// 读取不同类型配置
String value = PropertiesUtils.getString(props, "key");
Integer port = PropertiesUtils.getInteger(props, "port", 8080);
Long timeout = PropertiesUtils.getLong(props, "timeout", 30000L);
Boolean enabled = PropertiesUtils.getBoolean(props, "enabled", false);
Double rate = PropertiesUtils.getDouble(props, "rate", 0.5);

// 保存配置
PropertiesUtils.saveToFileSystem(props, "D:/config.properties");
```

#### Freemarker 模板

> 需要自行引入 `org.freemarker:freemarker`。

```java
// 获取默认配置
Configuration defaultConfig = FreemarkerUtils.getDefaultConfiguration();

// 创建自定义配置
Properties properties = new Properties();
properties.setProperty("template_update_delay", "1000");
Configuration customConfig = FreemarkerUtils.createConfiguration(properties);

// 模板数据
Map<String, Object> data = new HashMap<>();
data.put("name", "张三");
data.put("age", 30);
data.put("city", "北京");

// 渲染字符串模板
String templateContent = "您好，${name}！您今年${age}岁，来自${city}。";
String result = FreemarkerUtils.renderTemplate(templateContent, data);

// 使用自定义配置渲染字符串模板
String customResult = FreemarkerUtils.renderTemplate(templateContent, data, customConfig);

// 渲染文件模板
String templatePath = "D:/templates/welcome.ftl";
String fileResult = FreemarkerUtils.renderFileTemplate(templatePath, data);
String customFileResult = FreemarkerUtils.renderFileTemplate(templatePath, data, customConfig);

// 渲染字符串模板到文件
FreemarkerUtils.renderTemplateToFile(templateContent, data, "D:/output.txt");

// 渲染文件模板到文件
FreemarkerUtils.renderFileTemplateToFile(templatePath, data, "D:/output.txt");

// 渲染文件模板到输出流
ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
FreemarkerUtils.renderFileTemplateToStream(templatePath, data, outputStream);
String streamResult = outputStream.toString(FreemarkerUtils.DEFAULT_ENCODING);
```

#### ID 生成

`IdGenerator` 提供 UUID、雪花算法、时间戳、自增、随机 ID；`DateIdTool` 提供按日期趋势递增的 ID：

```java
// UUID（带连字符）
String uuid = IdGenerator.generateUUID();

// UUID（无连字符）
String simpleUuid = IdGenerator.generateUUIDWithoutDash();

// 雪花算法 ID
long snowflakeId = IdGenerator.getInstance().generateSnowflakeId();

// 时间戳 ID（毫秒 / 秒）
long timestampId = IdGenerator.generateTimestampId();
long timestampSecondId = IdGenerator.generateTimestampSecondId();

// 自增 ID
long incrementId = IdGenerator.generateIncrementId();
String prefixedId = IdGenerator.generateIncrementIdWithPrefix("USER_");

// 指定长度随机 ID
String randomId = IdGenerator.generateRandomId(16);

// 日期趋势递增 ID，格式：yyyyMMdd + 8 位递增数字
String dateId = DateIdTool.generateId();

// 带业务类型前缀，格式：业务类型 + yyyyMMdd + 8 位递增数字
String orderId = DateIdTool.generateIdWithBusinessType("ORDER");
```

#### JWT 令牌

> 密钥长度需不少于 256 位（32 字节），否则构造 `JwtUtils` 时会抛出 `JOSEException`。

```java
String secretKey = "your_256_bit_secret_key_at_least_32_bytes";
JwtUtils jwtUtils = new JwtUtils(secretKey);

// 生成 JWT 令牌（有效期 1 小时）
Map<String, Object> claims = new HashMap<>();
claims.put("username", "张三");
claims.put("roles", Arrays.asList("admin", "user"));

Date expiration = DateUtil.addHours(new Date(), 1);
String token = jwtUtils.createToken("123", claims, expiration);

// 验证令牌（校验签名与过期时间）
boolean valid = jwtUtils.validateToken(token);

// 读取自定义声明
Object username = jwtUtils.getClaim(token, "username");

// 获取过期时间
Date expirationTime = jwtUtils.getExpirationTime(token);
```

#### 日志工具

`LogUtil` 提供静态日志输出方法；业务代码推荐使用 Lombok 的 `@Slf4j`：

```java
// 使用 LogUtil
LogUtil.debug("调试信息");
LogUtil.info("信息日志");
LogUtil.warn("警告日志");
LogUtil.error("错误日志");
LogUtil.error("操作失败", exception);

// 推荐在类上使用 @Slf4j，直接使用 log 变量
// log.info("用户 {} 登录成功，IP 地址：{}", "张三", "192.168.1.1");
```

#### 邮件工具

> 需要自行引入 JavaMail 依赖（`javax.mail-api`、`com.sun.mail:javax.mail`）。

##### 发送邮件

```java
String host = "smtp.example.com";
int port = 587;
String username = "your_email@example.com";
String password = "your_password";
String from = "your_email@example.com";
String to = "recipient@example.com";

// 发送纯文本邮件（最后一个参数表示是否使用 SSL）
boolean sent = MailUtils.sendTextMail(host, port, username, password, from, to,
        "测试邮件", "这是一封测试邮件", true);

// 发送 HTML 邮件
boolean htmlSent = MailUtils.sendHtmlMail(host, port, username, password, from, to,
        "HTML 测试邮件", "<h1>测试邮件</h1><p>这是一封 HTML 格式的测试邮件</p>", true);

// 发送带附件的邮件
boolean attachmentSent = MailUtils.sendMailWithAttachments(host, port, username, password, from, to,
        "带附件的测试邮件", "这是一封带附件的测试邮件",
        new File[]{new File("test.txt")}, true, false);
```

##### 读取与搜索邮件

```java
// 连接邮件服务器（POP3 或 IMAP）
Store store = MailReaderUtils.connect(MailReaderUtils.ProtocolType.IMAP,
        "imap.example.com", 993, "your_email@example.com", "your_password", true);

// 打开文件夹并读取最近 10 封邮件
Folder folder = MailReaderUtils.getFolder(store, "INBOX");
List<MailReaderUtils.MailInfo> mails = MailReaderUtils.getMailList(folder, 10);
for (MailReaderUtils.MailInfo mail : mails) {
    System.out.println(mail.getSubject() + " - " + mail.getFrom() + " - " + mail.getSentDate());
}

// 读取邮件详情（正文与附件）
Message[] messages = folder.getMessages();
MailReaderUtils.MailDetail detail = MailReaderUtils.getMailDetail(messages[messages.length - 1]);
System.out.println("文本正文：" + detail.getTextContent());
if (detail.getAttachments() != null && !detail.getAttachments().isEmpty()) {
    File saved = MailReaderUtils.downloadAttachment(detail.getAttachments().get(0), "D:/mail");
}

// 搜索邮件（以主题包含关键字为例）
List<MailReaderUtils.MailInfo> searched = MailReaderUtils.searchMails(folder,
        new SubjectTerm("通知"), 10);

// 关闭连接
MailReaderUtils.closeConnection(folder, store);
```

##### 删除邮件

```java
Store store = MailReaderUtils.connect(MailReaderUtils.ProtocolType.IMAP,
        "imap.example.com", 993, "your_email@example.com", "your_password", true);

Folder folder = MailDeleterUtils.openFolderForWrite(store, "INBOX");

// 按索引、范围、搜索条件或全部删除
boolean deleted = MailDeleterUtils.deleteMessageByIndex(folder, 0);
int count = MailDeleterUtils.deleteMessagesBySearchTerm(folder, new SubjectTerm("广告"));
// int all = MailDeleterUtils.deleteAllMessages(folder);

// 关闭文件夹并提交删除（expunge=true）
MailDeleterUtils.closeFolder(folder, true);
```

#### URL 处理

`UrlUtils` 提供 URL 编解码：

```java
// URL 编码 / 解码（默认 UTF-8）
String encoded = UrlUtils.encode("https://example.com/path?name=张三&age=25");
String decoded = UrlUtils.decode(encoded);

// 指定字符集
String gbkEncoded = UrlUtils.encode("张三", "GBK");
String gbkDecoded = UrlUtils.decode(gbkEncoded, "GBK");
```

### 七牛云对象存储工具

> 需要自行引入 `com.qiniu:qiniu-java-sdk`。

#### 初始化配置

```java
QiniuConfig config = new QiniuConfig();
config.setAccessKey("your_access_key");
config.setSecretKey("your_secret_key");
config.setBucket("your_bucket");
config.setDomain("https://your_domain");
config.setRegion("z0"); // z0-华东、z1-华北、z2-华南、na0-北美、as0-亚太（默认华东）
config.setUploadTimeout(30000); // 上传超时时间（毫秒）
config.setDownloadExpire(3600); // 私有下载链接过期时间（秒）

QiniuUtils qiniuUtils = new QiniuUtils(config);
```

#### 文件上传

```java
// 从本地文件上传，返回 DefaultPutRet
DefaultPutRet putRet = qiniuUtils.uploadFile("D:/upload/test.jpg", "test.jpg");
System.out.println("上传成功，key：" + putRet.key + "，访问地址：" + qiniuUtils.getPublicUrl(putRet.key));

// 从字节数组上传
byte[] data = "Hello Qiniu".getBytes();
DefaultPutRet byteRet = qiniuUtils.uploadBytes(data, "hello.txt");

// 从输入流上传（需传入文件大小）
try (InputStream inputStream = new FileInputStream("D:/upload/test.jpg")) {
    DefaultPutRet streamRet = qiniuUtils.uploadStream(inputStream, "stream.jpg", new File("D:/upload/test.jpg").length());
}
```

#### 访问链接

```java
// 公开访问链接
String publicUrl = qiniuUtils.getPublicUrl("test.jpg");

// 私有访问链接（带签名，默认使用 downloadExpire 过期时间）
String privateUrl = qiniuUtils.getPrivateUrl("test.jpg");

// 指定过期时间（秒）
String customPrivateUrl = qiniuUtils.getPrivateUrl("test.jpg", 600);

// 生成上传凭证
String uploadToken = qiniuUtils.generateUploadToken();
String expiringToken = qiniuUtils.generateUploadToken(3600);
```

#### 文件管理

```java
// 删除文件
boolean deleted = qiniuUtils.deleteFile("test.jpg");

// 重命名（同存储空间内移动）
boolean renamed = qiniuUtils.renameFile("test.jpg", "new_test.jpg");

// 复制文件
boolean copied = qiniuUtils.copyFile("test.jpg", "copy_test.jpg");

// 移动 / 复制到其他存储空间
boolean moved = qiniuUtils.moveFile("test.jpg", "target_bucket", "test.jpg");
boolean copiedToBucket = qiniuUtils.copyFile("test.jpg", "target_bucket", "test.jpg");
```

### 加密解密工具

#### AES 加解密

> 推荐使用 GCM 模式（`encrypt` / `decrypt`），自带随机 IV 与完整性校验。

```java
// 生成默认 256 位密钥
SecretKey key = AESUtil.generateKey();

// 加密 / 解密（GCM 模式，密文为 Base64，包含 IV）
String ciphertext = AESUtil.encrypt("Hello AES", key);
String plaintext = AESUtil.decrypt(ciphertext, key);

// 密钥导出 / 导入
String keyString = AESUtil.exportKey(key);
SecretKey restoredKey = AESUtil.importKeyFromString(keyString);

// 其他模式
byte[] keyBytes = AESUtil.generateKeyBytes();
String ecbCipher = AESUtil.encryptWithECB("Hello AES", keyBytes);
String ecbPlain = AESUtil.decryptWithECB(ecbCipher, keyBytes);
```

#### RSA 加解密与签名

```java
// 生成密钥对（默认 2048 位）
KeyPair keyPair = RSAUtil.generateKeyPair();

// 公钥加密、私钥解密
String ciphertext = RSAUtil.encryptByPublicKey("Hello RSA", keyPair.getPublic());
String plaintext = RSAUtil.decryptByPrivateKey(ciphertext, keyPair.getPrivate());

// 私钥签名、公钥验签
String signature = RSAUtil.sign("Hello RSA", keyPair.getPrivate());
boolean verified = RSAUtil.verify("Hello RSA", keyPair.getPublic(), signature);

// 密钥导入导出（Base64）
String publicKeyStr = RSAUtil.exportPublicKey(keyPair.getPublic());
String privateKeyStr = RSAUtil.exportPrivateKey(keyPair.getPrivate());
PublicKey publicKey = RSAUtil.importPublicKey(publicKeyStr);
PrivateKey privateKey = RSAUtil.importPrivateKey(privateKeyStr);
```

#### 摘要算法

```java
// MD5 / SHA 系列（均返回十六进制小写字符串）
String md5 = DigestUtil.md5("Hello MD5");
String sha1 = DigestUtil.sha1("Hello SHA1");
String sha256 = DigestUtil.sha256("Hello SHA256");
String sha512 = DigestUtil.sha512("Hello SHA512");

// 文件摘要
String fileMd5 = DigestUtil.md5File("D:/test.txt");

// HMAC
String hmac = DigestUtil.hmacSha256("Hello HMAC", "secret_key");
```

#### DSA 签名

```java
// 生成密钥对（默认 2048 位）
KeyPair keyPair = DSAUtil.generateKeyPair();

// 签名与验签
String signature = DSAUtil.sign("Hello DSA", keyPair.getPrivate());
boolean verified = DSAUtil.verify("Hello DSA", keyPair.getPublic(), signature);
```

> `io.github.jukejuke.tool.crypto.SecureUtil` 已标记 `@Deprecated`，请改用 `AESUtil`、`RSAUtil`、`DigestUtil`、`DSAUtil`。

### 系统工具类

#### Hosts 文件管理

> 修改系统 Hosts 文件通常需要管理员权限。

```java
// 默认操作系统 Hosts 文件，也可传入自定义路径
HostsFileManager hostsFileManager = new HostsFileManager();

// 读取 Hosts 文件
List<String> hosts = hostsFileManager.readHostsFile();

// 添加 / 删除映射
boolean added = hostsFileManager.addHostMapping("127.0.0.1", "example.local");
boolean removed = hostsFileManager.removeHostMapping("example.local");

// 查找映射
String ip = hostsFileManager.findHostMapping("example.local");
Map<String, String> all = hostsFileManager.getAllHostMappings();

// 备份与恢复
String backupPath = hostsFileManager.backupHostsFile();
hostsFileManager.restoreHostsFile(backupPath);
```

#### DNS 与 IP 解析工具

```java
// 使用指定 DNS 服务器解析 A 记录
List<String> ips = DnsResolver.resolveARecord("www.example.com", "8.8.8.8");

// DNS over HTTPS 查询（dohHost 为服务主机名）
DoHQuery dohQuery = new DoHQuery();
List<String> dohIps = dohQuery.query("dns.alidns.com", "www.example.com", "A");

// 通过 HTTP 代理进行 DoH 查询
DoHWithHttpProxy proxyDoh = new DoHWithHttpProxy();
List<String> proxyIps = proxyDoh.queryWithProxy("127.0.0.1", 7890,
        "dns.alidns.com", "www.example.com", "A");

// 通过代理使用 dnsjava 解析
List<String> dnsJavaIps = ProxyDnsResolver.resolveViaDnsJava("www.example.com",
        "8.8.8.8", "127.0.0.1", 7890);

// 本机 DNS 解析
IPAddressResolver resolver = new IPAddressResolver();
List<String> addressList = resolver.getIpAddresses("www.example.com");
String firstIp = resolver.getFirstIpAddress("www.example.com");
boolean resolvable = resolver.isResolvable("www.example.com");

// 通过代理解析域名 IP
ProxyIPAddressResolver proxyResolver = new ProxyIPAddressResolver("127.0.0.1", 7890);
List<String> proxyAddressList = proxyResolver.getIpAddresses("www.example.com");
```

#### 进程管理

```java
// 根据当前操作系统创建进程管理器（Windows 使用 taskkill，Linux 使用 kill）
ProcessManager processManager = ProcessManagerFactory.createProcessManager(
        "C:/Windows/System32/notepad.exe", "notepad.exe");

// 启动、检查、重启、停止
boolean started = processManager.start();
boolean running = processManager.isRunning();
processManager.restart();
boolean stopped = processManager.stop();

// 执行命令并返回输出
String output = ProcessManagerFactory.executeCommand("echo hello");
```

### 数据库工具

#### MySQL 工具（静态单数据源）

> 需要自行引入 `mysql:mysql-connector-java` 与 `com.zaxxer:HikariCP`。

```java
// 方式 1：从默认配置文件 mysql-template.properties 初始化
MysqlUtils.init();

// 方式 2：从指定 classpath 配置文件初始化
MysqlUtils.init("mysql.properties");

// 方式 3：使用配置对象初始化
MysqlConfig config = new MysqlConfig();
config.setUrl("jdbc:mysql://localhost:3306/test?useSSL=false&serverTimezone=Asia/Shanghai");
config.setUser("root");
config.setPass("password");
config.setShowSql(true);
config.setFormatSql(true);
config.setShowParams(true);
config.setMaximumPoolSize(10);
MysqlUtils.init(config);

// 更新操作
int affectedRows = MysqlUtils.update("INSERT INTO users(name, age) VALUES (?, ?)", "张三", 25);

// 查询列表
List<Map<String, Object>> users = MysqlUtils.selectList("SELECT * FROM users WHERE age > ?", 18);

// 查询单条
Map<String, Object> user = MysqlUtils.selectOne("SELECT * FROM users WHERE id = ?", 1);

// 从文件 / classpath 资源读取 SQL 并执行
List<Map<String, Object>> fileResult = MysqlUtils.selectListFromFile("D:/sql/query.sql");
List<Map<String, Object>> resourceResult = MysqlUtils.selectListFromResource("sql/query.sql");
int updated = MysqlUtils.updateFromResource("sql/update.sql", 1);

// 关闭连接池
MysqlUtils.shutdown();
```

#### 多数据源工具（实例化）

`DatabaseConfig`、`DatabaseClient`、`DatabaseManager` 为实例化对象，可同时管理多个不同数据库连接。

```java
// 构建配置（也可使用 new DatabaseConfig().loadFromClasspath("database.properties")）
DatabaseConfig config = DatabaseConfig.builder()
        .url("jdbc:mysql://localhost:3306/test?useSSL=false&serverTimezone=Asia/Shanghai")
        .user("root")
        .pass("password")
        .showSql(true)
        .formatSql(true)
        .showParams(true)
        .maximumPoolSize(10)
        .build();

// 创建数据库客户端
DatabaseClient client = new DatabaseClient(config);

int affectedRows = client.update("INSERT INTO users(name, age) VALUES (?, ?)", "张三", 25);
List<Map<String, Object>> users = client.selectList("SELECT * FROM users WHERE age > ?", 18);
Map<String, Object> user = client.selectOne("SELECT * FROM users WHERE id = ?", 1);

// 关闭客户端连接池
client.close();

// 多数据源管理
DatabaseManager manager = new DatabaseManager();
manager.register("main", config);
manager.register("report", new DatabaseClient("jdbc:mysql://localhost:3306/report", "root", "password"));

DatabaseClient mainClient = manager.get("main");
Set<String> names = manager.names();

manager.close("report");
manager.closeAll();
```

`DatabaseConfig` 还支持从配置文件加载，配置键包括 `url`、`user`、`pass`、`showSql`、`formatSql`、`showParams`、`sqlLevel`、`minimumIdle`、`maximumPoolSize`、`connectionTimeout`、`idleTimeout`、`maxLifetime`、`connectionTestQuery`、`connectionTestOnBorrow`。

### 图片处理工具

提供图片压缩和缩放功能：

```java
// 压缩图片（保持原尺寸，默认质量 0.8）
boolean success = ImageUtils.compressImage("input.jpg", "output.jpg");

// 指定压缩质量
boolean success2 = ImageUtils.compressImage("input.jpg", "output.jpg", 0.7f);

// 指定最大宽度（等比例缩放）
boolean success3 = ImageUtils.compressImage("input.jpg", "output.jpg", 0.8f, 1920);

// 指定最大宽度和高度
boolean success4 = ImageUtils.compressImage("input.jpg", "output.jpg", 0.8f, 1920, 1080);

// 压缩到指定大小（KB）
boolean success5 = ImageUtils.compressImageToSize("input.jpg", "output.jpg", 500);
```

### 数学计算工具

提供 `BigDecimalMath` 以及 `DoubleMath`、`FloatMath`、`IntegerMath`、`LongMath` 包装类型计算工具，避免浮点精度问题：

```java
BigDecimal a = new BigDecimal("10.5");
BigDecimal b = new BigDecimal("3.2");

// 四则运算
BigDecimal sum = BigDecimalMath.add(a, b);
BigDecimal diff = BigDecimalMath.subtract(a, b);
BigDecimal product = BigDecimalMath.multiply(a, b);
BigDecimal quotient = BigDecimalMath.divide(a, b);
BigDecimal quotient2 = BigDecimalMath.divide(a, b, 4);
BigDecimal remainder = BigDecimalMath.remainder(a, b);

// 比较运算
boolean greater = BigDecimalMath.greaterThan(a, b);
boolean less = BigDecimalMath.lessThan(a, b);
boolean equal = BigDecimalMath.equals(a, b);

// 取整、最值、幂运算
BigDecimal rounded = BigDecimalMath.round(a, 2);
BigDecimal max = BigDecimalMath.max(a, b);
BigDecimal min = BigDecimalMath.min(a, b);
BigDecimal pow = BigDecimalMath.pow(a, 2);

// 类型转换
BigDecimal bd = BigDecimalMath.toBigDecimal("123.45");
int intValue = BigDecimalMath.toInt(bd);
double doubleValue = BigDecimalMath.toDouble(bd);
String plain = BigDecimalMath.toPlainString(bd);

// 包装类型工具示例
Double d = DoubleMath.add(0.1, 0.2);
Integer i = IntegerMath.multiply(3, 4);
```

### ZIP 压缩工具

提供文件和目录的压缩与解压功能：

```java
// 压缩单个文件
boolean success = ZipUtils.zipFile("file.txt", "file.zip");

// 压缩目录
boolean success2 = ZipUtils.zipDirectory("documents/", "documents.zip");

// 压缩多个文件或目录
String[] sources = {"file1.txt", "file2.txt", "images/"};
boolean success3 = ZipUtils.zipFiles(sources, "archive.zip");

// 解压 ZIP 文件
boolean success4 = ZipUtils.unzip("archive.zip", "dest/");

// 指定字符集（解决中文乱码问题）
boolean success5 = ZipUtils.zipFile("file.txt", "file.zip", StandardCharsets.UTF_8);
boolean success6 = ZipUtils.unzip("archive.zip", "dest/", StandardCharsets.UTF_8);
```

### 许可证管理

#### 硬件信息获取

```java
// 获取硬件信息
String hardwareId = HardwareUtils.generateHardwareId();
String cpuSerial = HardwareUtils.getCpuSerial();
String diskSerial = HardwareUtils.getHardDiskSerial();
List<String> macAddresses = HardwareUtils.getMacAddresses();
String firstMac = HardwareUtils.getFirstMacAddress();
String osName = HardwareUtils.getOsName();
```

#### 许可证生成与验证

> 使用 HMAC 方式时密钥长度需不少于 256 位（32 字节）；也可使用 RSA 公私钥构造 `LicenseUtils`。

```java
String secret = "your_256_bit_secret_key_at_least_32_bytes";
LicenseUtils licenseUtils = new LicenseUtils(secret);

// 构建授权信息
LicenseInfo licenseInfo = new LicenseInfo();
licenseInfo.setProductName("MyApp");
licenseInfo.setProductVersion("1.0.0");
licenseInfo.setLicensee("某公司");
licenseInfo.setHardwareId(HardwareUtils.generateHardwareId());
licenseInfo.setExpirationDate(DateUtil.addDays(new Date(), 365)); // 365 天有效期

// 生成授权码
String licenseCode = licenseUtils.generateLicense(licenseInfo);

// 验证授权码
boolean valid = licenseUtils.validateLicense(licenseCode);

// 解析授权信息
LicenseInfo parsed = licenseUtils.parseLicense(licenseCode);

// 校验硬件绑定、功能开关与过期时间
boolean hardwareMatched = licenseUtils.validateHardwareBinding(licenseCode, HardwareUtils.generateHardwareId());
boolean hasFeature = licenseUtils.hasFeature(licenseCode, "report");
Date expirationDate = licenseUtils.getExpirationTime(licenseCode);

// 生成简单授权码
String simpleLicense = licenseUtils.generateSimpleLicense("MyApp", "某公司", DateUtil.addDays(new Date(), 30));
```

### API 响应封装

> 统一响应封装位于 `io.github.jukejuke.api` 包；`io.github.jukejuke.tool.response` 包下的 `ApiResponse`、`ResponseStatus`、`ResponseUtils` 已标记 `@Deprecated`，建议使用 `api` 包。

#### 统一响应结果

```java
// 成功响应
ApiResponse<String> successResponse = ApiResponse.success("操作成功");
ApiResponse<Void> emptyResponse = ApiResponse.success();

// 失败响应
ApiResponse<String> failResponse = ApiResponse.fail(ApiCode.INTERNAL_SERVER_ERROR, "操作失败");
ApiResponse<String> failByCode = ApiResponse.fail(ApiCode.BAD_REQUEST);
ApiResponse<String> failCustom = ApiResponse.fail(500, "自定义错误");

// 带数据的响应
User user = new User(1, "张三", 25, "zhangsan@example.com");
ApiResponse<User> dataResponse = ApiResponse.success(user);

// 获取字段
System.out.println(dataResponse.getCode());
System.out.println(dataResponse.getMessage());
System.out.println(dataResponse.getData());
```

#### 分页请求与分页响应

```java
// 分页请求
PageRequest pageRequest = PageRequest.of(1, 10);
int offset = pageRequest.getOffset();
PageRequest sortedRequest = PageRequest.of(1, 20, "create_time", "DESC");

// 分页响应
List<User> userList = new ArrayList<>();
userList.add(new User(1, "张三", 25, "zhangsan@example.com"));
userList.add(new User(2, "李四", 30, "lisi@example.com"));

PageResponse<User> pageResponse = PageResponse.of(100, 10, 1, userList);
System.out.println("总记录数：" + pageResponse.getTotal());
System.out.println("每页记录数：" + pageResponse.getPageSize());
System.out.println("当前页码：" + pageResponse.getPageNum());
System.out.println("总页数：" + pageResponse.getPages());
System.out.println("数据列表：" + pageResponse.getList());

// 包装为 ApiResponse
ApiResponse<PageResponse<User>> wrapped = pageResponse.toApiResponse();
```

## 项目结构

### 核心模块

- **地理编码服务**：`src/main/java/io/github/jukejuke/map/`
  - 高德地图：`amap/` 目录（POI 搜索位于 `amap/poi2/`）
  - 天地图：`tianditu/` 目录
  - 本地坐标转换：`util/` 目录

- **企业微信 API**：`src/main/java/io/github/jukejuke/wecom/`
  - 访问凭证：`auth/` 目录
  - 微信客服：`kf/` 目录

- **通用工具类**：`src/main/java/io/github/jukejuke/tool/`
  - 注解工具：`annotation/` 目录
  - Bean 转换工具：`bean/` 目录
  - 配置文件处理：`config/` 目录
  - 加密解密工具：`crypto/` 目录（`aes/`、`rsa/`、`digest/`、`dsa/`）
  - 数据库工具：`database/` 目录
  - 日期时间处理：`date/` 目录
  - DNS 解析工具：`dns/` 目录
  - Excel 工具：`excel/` 目录
  - 进程管理：`exec/` 目录
  - 文件操作：`file/` 目录
  - Freemarker 模板：`freemarker/` 目录
  - HTTP 请求：`http/` 目录
  - ID 生成：`id/` 目录
  - 图片处理：`image/` 目录
  - IP 解析：`ip/` 目录
  - JWT 令牌：`jwt/` 目录
  - 许可证管理：`license/` 目录
  - 日志工具：`log/` 目录
  - 邮件工具：`mail/` 目录
  - 数学计算：`math/` 目录
  - MySQL 工具：`mysql/` 目录
  - 响应封装（已废弃）：`response/` 目录
  - 字符串处理：`string/` 目录
  - URL 处理：`url/` 目录
  - ZIP 压缩：`zip/` 目录

- **七牛云对象存储**：`src/main/java/io/github/jukejuke/qiniu/`

- **API 响应封装**：`src/main/java/io/github/jukejuke/api/`

### 测试模块

- **测试代码**：`src/test/java/io/github/jukejuke/`
  - 包含各个模块的测试用例和示例代码（部分 `*Example` 类提供 `main` 方法示例）

## 常见问题与解决方案

### 地理编码服务

**问题**：调用地理编码服务时返回错误信息

**解决方案**：
1. 检查 API 密钥是否正确
2. 检查网络连接是否正常
3. 检查请求参数是否符合 API 要求
4. 查看响应中的 `status`、`info` / `msg` 字段了解错误原因

### Excel 工具

**问题**：导出大量数据时内存溢出

**解决方案**：使用流式导出方法 `exportWithAnnotationStreaming` 或 `exportWithStream`，这些方法使用 SXSSFWorkbook，会将数据写入临时文件，避免内存溢出。

**问题**：出现 `NoClassDefFoundError: org/apache/poi/...`

**解决方案**：本库将 POI 声明为 `provided`，需在项目中自行引入 `poi` 和 `poi-ooxml`。

### HTTP 工具

**问题**：HTTP 请求超时

**解决方案**：
1. 检查网络连接是否正常
2. 检查目标服务器是否可访问
3. 注意 `HttpUtil` 内部会关闭 JVM 全局的 SSL 校验（影响 `HttpsURLConnection` 默认行为），生产环境对 TLS 校验有要求时建议改用 OkHttp 自行控制

### 企业微信接口

**问题**：调用接口返回错误码

**解决方案**：
1. 确认 `corpId`、`corpSecret` 正确，且 `access_token` 未过期
2. 检查应用是否具有对应接口权限
3. 根据响应中的 `errcode`、`errmsg` 排查具体原因

### 数据库工具

**问题**：出现 `NoClassDefFoundError: com/zaxxer/hikari/HikariDataSource`

**解决方案**：需自行引入 `mysql:mysql-connector-java` 与 `com.zaxxer:HikariCP`。

### 七牛云工具

**问题**：文件上传失败

**解决方案**：
1. 检查七牛云配置是否正确（Access Key、Secret Key、Bucket、Region 等）
2. 检查网络连接是否正常
3. 检查文件是否存在且可读取
4. 查看七牛云文档，了解错误码含义

## 总结

JK Tool 是一个功能丰富的 Java 工具库，提供地理编码服务、坐标转换、企业微信 API、通用工具类、七牛云对象存储工具、加密解密工具、系统工具类、数据库操作和 API 响应封装等功能。该项目设计简洁，使用方便，适用于各种 Java 应用场景。

通过本文档，您应该已经了解了 JK Tool 的主要功能和使用方法。如果您在使用过程中遇到任何问题，请参考常见问题与解决方案部分，或查看项目的测试代码和示例代码。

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
