# JK Tool

JK Tool is a Java-based utility library that provides geocoding services, coordinate conversion, WeCom (Enterprise WeChat) APIs, general utilities, Qiniu Cloud object storage tools, encryption and decryption tools, system utilities, database tools, and API response wrappers. This project is suitable for Java applications that need to integrate various tool functions.

## Quick Start

### Requirements

- **JDK 11 or higher**
- **Maven 3.0+**

### Adding Dependencies

#### Maven

Add the following dependency to your project's `pom.xml`:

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

#### Direct Download

Click the link below to download `jk-tool-X.X.X.jar`:

- [Maven Central Repository](https://repo1.maven.org/maven2/io/github/jukejuke/jk-tool/0.0.9/)

### Optional Dependencies

Core dependencies (`okhttp`, `fastjson2`, `nimbus-jose-jwt`, `lombok`) are pulled in transitively. The following features rely on `provided`-scoped libraries, so you need to add them yourself when using the corresponding modules:

| Feature | Dependency |
| --- | --- |
| Excel import/export | `org.apache.poi:poi`, `org.apache.poi:poi-ooxml` |
| Freemarker templates | `org.freemarker:freemarker` |
| Mail send/receive | `javax.mail:javax.mail-api`, `com.sun.mail:javax.mail` |
| Qiniu Cloud object storage | `com.qiniu:qiniu-java-sdk` |
| MySQL / Database | `mysql:mysql-connector-java`, `com.zaxxer:HikariCP` |
| DNS resolution (dnsjava) | `dnsjava:dnsjava` |
| Logging | `org.slf4j:slf4j-api` and a logging implementation |

## Core Feature Modules

### Geocoding Service

#### Amap Service

> In Amap responses, `status` is a string and `"1"` indicates success.

##### Reverse Geocoding

Convert latitude and longitude to structured address information:

```java
// Initialize reverse geocoder
AmapRegeoCoder amapRegeoCoder = new AmapRegeoCoder.Builder("your_api_key").build();

// Execute reverse geocoding
AmapRegeoCoder.AmapResponse response = amapRegeoCoder.reverseGeocode(116.397428, 39.90923);

// Parse response result
if ("1".equals(response.getStatus())) {
    AmapRegeoCoder.AmapResponse.Regeocode regeocode = response.getRegeocode();
    System.out.println("Formatted address: " + regeocode.getFormattedAddress());

    AmapRegeoCoder.AmapResponse.AddressComponent component = regeocode.getAddressComponent();
    System.out.println("Province: " + component.getProvince());
    System.out.println("City: " + component.getCity());
    System.out.println("District: " + component.getDistrict());
    System.out.println("Township: " + component.getTownship());

    if (component.getStreetNumber() != null) {
        System.out.println("Number: " + component.getStreetNumber().getNumber());
        System.out.println("Street: " + component.getStreetNumber().getStreet());
    }
}
```

##### Geocoding

Convert address information to latitude and longitude:

```java
// Initialize geocoder
AmapGeoCoder amapGeoCoder = new AmapGeoCoder.Builder("your_api_key").build();

// Execute geocoding (city is optional)
AmapGeoCoder.AmapGeoResponse response = amapGeoCoder.geoCode("Beijing", "Beijing");

// Parse response result
if ("1".equals(response.getStatus()) && response.getGeocodes() != null && !response.getGeocodes().isEmpty()) {
    AmapGeoCoder.AmapGeoResponse.Geocode geocode = response.getGeocodes().get(0);
    String[] location = geocode.getLocation().split(",");
    System.out.println("Longitude: " + location[0]);
    System.out.println("Latitude: " + location[1]);
    System.out.println("Formatted address: " + geocode.getFormatted_address());
}
```

##### District Query

Query district information by keyword:

```java
// Initialize district query
AmapDistrictQuery districtQuery = new AmapDistrictQuery.Builder("your_api_key").build();

// Execute district query
AmapDistrictQuery.DistrictResponse response = districtQuery.query("Beijing");

// Parse response result
if ("1".equals(response.getStatus()) && response.getDistricts() != null) {
    for (AmapDistrictQuery.DistrictResponse.District district : response.getDistricts()) {
        System.out.println("District name: " + district.getName());
        System.out.println("District code: " + district.getAdCode());
        System.out.println("Center point: " + district.getCenter());
    }
}
```

##### Coordinate Conversion

Coordinate conversion via the Amap API:

```java
// Initialize coordinate converter
AmapCoordinateConverter converter = new AmapCoordinateConverter.Builder("your_api_key").build();

// Execute coordinate conversion (source system: GPS, MAPBAR, BAIDU or AUTONAVI)
AmapCoordinateConverter.AmapCoordinateResponse response =
        converter.convert("116.397428,39.90923", AmapCoordinateConverter.CoordinateSystem.GPS);

// Parse response result
if ("1".equals(response.getStatus())) {
    System.out.println("Converted locations: " + response.getLocations());
}
```

##### POI Search

Supports keyword search, around search, polygon search, and ID lookup:

```java
// Initialize POI searcher
AmapPoiSearcher poiSearcher = new AmapPoiSearcher.Builder("your_api_key").build();

// Keyword search: keywords, types (may be null), region
AmapPoiSearcher.AmapPoiResponse response = poiSearcher.searchPoi("restaurant", null, "Beijing");

// Around search: location is "longitude,latitude", radius is in meters
// AmapPoiSearcher.AmapPoiResponse around = poiSearcher.searchAround("116.397428,39.90923", 1000, "restaurant");

// Parse response result
if ("1".equals(response.getStatus()) && response.getPois() != null) {
    for (AmapPoiSearcher.AmapPoiResponse.Poi poi : response.getPois()) {
        System.out.println("Name: " + poi.getName());
        System.out.println("Address: " + poi.getAddress());
        System.out.println("Coordinates: " + poi.getLocation());
        System.out.println("Phone: " + poi.getTel());
    }
}
```

#### Tianditu Service

> In Tianditu responses, `status` is a string and `"0"` indicates success.

##### Geocoding and Reverse Geocoding

```java
// Initialize Tianditu geocoder
TiandituGeocoder tiandituGeocoder = new TiandituGeocoder.Builder("your_api_key").build();

// Forward geocoding
TiandituGeocoder.GeocodeResponse geoResponse = tiandituGeocoder.geocode("Beijing");
if ("0".equals(geoResponse.getStatus()) && geoResponse.getLocation() != null) {
    System.out.println("Longitude: " + geoResponse.getLocation().getLon());
    System.out.println("Latitude: " + geoResponse.getLocation().getLat());
}

// Reverse geocoding
TiandituGeocoder.TiandituResponse response = tiandituGeocoder.reverseGeocode(116.397428, 39.90923);
if ("0".equals(response.getStatus()) && response.getResult() != null) {
    System.out.println("Formatted address: " + response.getResult().getFormatted_address());
    TiandituGeocoder.TiandituResponse.AddressComponent component =
            response.getResult().getAddressComponent();
    System.out.println("Province: " + component.getProvince());
    System.out.println("City: " + component.getCity());
    System.out.println("County: " + component.getCounty());
}
```

##### Administrative Region Query

```java
// Initialize administrative region query
TiandituAdministrative administrative = new TiandituAdministrative.Builder("your_api_key").build();

// Execute query (defaults: childLevel=0, extensions=true)
TiandituAdministrative.TiandituAdministrativeResponse response = administrative.queryAdministrative("Beijing");

// Parse response result
if (response.getStatus() == 0 && response.getData() != null && response.getData().getDistrict() != null) {
    for (TiandituAdministrative.TiandituAdministrativeResponse.District district
            : response.getData().getDistrict()) {
        System.out.println("Name: " + district.getName());
        System.out.println("Level: " + district.getLevel());
        System.out.println("Code: " + district.getGb());
    }
}
```

### Local Coordinate Conversion Utility

Local coordinate conversion supporting WGS-84, GCJ-02, and BD-09:

```java
// Create coordinate point
CoordinateConverter.Point wgs84Point = new CoordinateConverter.Point(116.397428, 39.90923); // Tiananmen, Beijing

// WGS-84 to GCJ-02
CoordinateConverter.Point gcj02Point = CoordinateConverter.wgs84ToGcj02(wgs84Point);

// GCJ-02 to BD-09
CoordinateConverter.Point bd09Point = CoordinateConverter.gcj02ToBd09(gcj02Point);

// BD-09 to GCJ-02
CoordinateConverter.Point backToGcj02 = CoordinateConverter.bd09ToGcj02(bd09Point);

// GCJ-02 to WGS-84
CoordinateConverter.Point backToWgs84 = CoordinateConverter.gcj02ToWgs84(backToGcj02);

// Direct conversion between WGS-84 and BD-09 is also supported
CoordinateConverter.Point bd09 = CoordinateConverter.wgs84ToBd09(wgs84Point);
CoordinateConverter.Point wgs84 = CoordinateConverter.bd09ToWgs84(bd09);
```

### WeCom (Enterprise WeChat) API

WeCom APIs live in the `io.github.jukejuke.wecom` package, are implemented with OkHttp, and target the official base URL `https://qyapi.weixin.qq.com` by default. All methods throw an `IOException` with a Chinese error message on failure.

#### Get access_token

```java
WeComAccessTokenApi accessTokenApi = new WeComAccessTokenApi();
WeComAccessTokenApi.AccessTokenResponse tokenResponse =
        accessTokenApi.getAccessToken("your_corp_id", "your_corp_secret");

if (tokenResponse.getErrcode() == null || tokenResponse.getErrcode() == 0) {
    String accessToken = tokenResponse.getAccessToken();
    System.out.println("access_token: " + accessToken + ", expires in: " + tokenResponse.getExpiresIn() + "s");
}
```

#### List Customer Service Accounts

```java
WeComKfAccountApi accountApi = new WeComKfAccountApi();
WeComKfAccountApi.AccountListResponse accountResponse = accountApi.listAccounts(accessToken, 0, 100);

if (accountResponse.getAccountList() != null) {
    for (WeComKfAccountApi.Account account : accountResponse.getAccountList()) {
        System.out.println("Open KF ID: " + account.getOpenKfid() + ", name: " + account.getName());
    }
}
```

#### Sync Customer Service Messages

```java
WeComKfMessageApi messageApi = new WeComKfMessageApi();

// Default: fetch 1000 messages, voice format Amr
WeComKfMessageApi.SyncMsgResponse syncResponse = messageApi.syncMessages(accessToken, openKfid);

if (syncResponse.getMsgList() != null) {
    for (WeComKfMessageApi.Message message : syncResponse.getMsgList()) {
        System.out.println("Message ID: " + message.getMsgid()
                + ", type: " + message.getMsgType()
                + ", external user: " + message.getExternalUserid());
        if ("text".equals(message.getMsgType()) && message.getText() != null) {
            System.out.println("Content: " + message.getText().getContent());
        }
    }
}

// Continue with cursor: cursor, token, limit (1~1000), voiceFormat (0-Amr, 1-Silk)
// messageApi.syncMessages(accessToken, openKfid, syncResponse.getNextCursor(), null, 1000, 0);
```

#### Send Customer Service Message

```java
WeComKfMessageApi messageApi = new WeComKfMessageApi();

WeComKfMessageApi.SendMsgRequest request = new WeComKfMessageApi.SendMsgRequest();
request.setTouser(externalUserid);
request.setOpenKfid(openKfid);
request.setMsgType("text");

WeComKfMessageApi.SendText text = new WeComKfMessageApi.SendText();
text.setContent("Hello, how can I help you?");
request.setText(text);

WeComKfMessageApi.SendMsgResponse sendResponse = messageApi.sendMessage(accessToken, request);
System.out.println("errcode: " + sendResponse.getErrcode() + ", msgid: " + sendResponse.getMsgid());
```

Supported message types are `text`, `image`, `voice`, `video`, `file`, `link`, `miniprogram`, `msgmenu`, `location`, and `ca_link`, corresponding to `SendText`, `SendImage`, `SendVoice`, `SendVideo`, `SendFile`, `SendLink`, `SendMiniprogram`, `SendMsgMenu`, `SendLocation`, and `SendCaLink`.

#### Get Service State

```java
WeComKfServiceStateApi stateApi = new WeComKfServiceStateApi();
WeComKfServiceStateApi.ServiceStateResponse stateResponse =
        stateApi.getServiceState(accessToken, openKfid, externalUserid);

System.out.println("Service state: " + stateResponse.getServiceState()
        + ", servicer: " + stateResponse.getServicerUserid());
```

### General Utilities

#### Excel Utility

> Add POI dependencies (`poi`, `poi-ooxml`) yourself.

##### Basic Export

```java
// Prepare data
List<User> userList = new ArrayList<>();
userList.add(new User(1, "Zhang San", 25, "zhangsan@example.com"));
userList.add(new User(2, "Li Si", 30, "lisi@example.com"));

// Define headers: field name -> column title
Map<String, String> headers = new HashMap<>();
headers.put("id", "ID");
headers.put("name", "Name");
headers.put("age", "Age");
headers.put("email", "Email");

// Export Excel
try (FileOutputStream fos = new FileOutputStream("users.xlsx")) {
    ExcelUtils.export(userList, headers, "User List", fos);
} catch (Exception e) {
    e.printStackTrace();
}
```

##### Annotation Configuration Export

First, use the `@ExcelColumn` annotation on your entity class:

```java
public class User {
    @ExcelColumn(name = "ID", order = 1, width = 10)
    private Integer id;

    @ExcelColumn(name = "Name", order = 2, width = 20)
    private String name;

    @ExcelColumn(name = "Age", order = 3, width = 10, alignment = ExcelAlignment.CENTER)
    private Integer age;

    @ExcelColumn(name = "Email", order = 4, width = 30)
    private String email;

    // Constructor, getters and setters
}
```

Then export using annotations:

```java
try (FileOutputStream fos = new FileOutputStream("users_annotation.xlsx")) {
    ExcelUtils.exportWithAnnotation(userList, "User List", fos);
} catch (Exception e) {
    e.printStackTrace();
}
```

##### Streaming Export

Suitable for large datasets to avoid memory overflow:

```java
try (FileOutputStream fos = new FileOutputStream("users_streaming.xlsx")) {
    ExcelUtils.exportWithAnnotationStreaming(userList, "User List", fos);
} catch (Exception e) {
    e.printStackTrace();
}
```

##### Supplier-Based Streaming Export

Fetch rows one by one through a `Supplier`; returning `null` ends the stream:

```java
AtomicInteger counter = new AtomicInteger(0);
Supplier<User> dataSupplier = () -> {
    int id = counter.incrementAndGet();
    if (id > 10000) {
        return null; // End of data
    }
    return new User(id, "User" + id, 20 + id % 30, "user" + id + "@example.com");
};

try (FileOutputStream fos = new FileOutputStream("users_supplier.xlsx")) {
    ExcelUtils.exportWithStream(fos, dataSupplier);
} catch (Exception e) {
    e.printStackTrace();
}
```

##### Import

```java
try (FileInputStream fis = new FileInputStream("users.xlsx")) {
    List<User> userList = ExcelUtils.importFromExcel(fis, User.class);
    System.out.println("Imported " + userList.size() + " records");
} catch (Exception e) {
    e.printStackTrace();
}
```

##### Streaming Import

Process rows one by one through a `Consumer`:

```java
List<User> importedUsers = new ArrayList<>();
Consumer<User> consumer = user -> importedUsers.add(user);

try (FileInputStream fis = new FileInputStream("users.xlsx")) {
    ExcelUtils.importWithStream(fis, User.class, consumer);
    System.out.println("Processed " + importedUsers.size() + " records");
} catch (Exception e) {
    e.printStackTrace();
}
```

#### HTTP Utility

```java
// GET request (no parameters)
String response = HttpUtil.get("https://api.example.com/users");

// GET request (with parameters)
Map<String, Object> params = new HashMap<>();
params.put("page", 1);
params.put("size", 10);
String responseWithParams = HttpUtil.get("https://api.example.com/users", params);

// GET request (with parameters and custom response charset)
String responseWithCharset = HttpUtil.get("https://api.example.com/users", params, "GBK");

// POST form request
Map<String, Object> postParams = new HashMap<>();
postParams.put("name", "Zhang San");
postParams.put("age", 25);
String postResponse = HttpUtil.post("https://api.example.com/users", postParams);

// POST JSON request
String json = "{\"name\": \"Zhang San\", \"age\": 25}";
String jsonResponse = HttpUtil.postJson("https://api.example.com/users", json);
```

#### String Utility

```java
// Null / blank checks
boolean empty = StringUtils.isEmpty("test");
boolean blank = StringUtils.isBlank("test");

// Split and join
String[] parts = StringUtils.split("a,b,c", ",");
String joined = StringUtils.join(Arrays.asList("a", "b", "c"), ",");

// Replace and remove whitespace
String replaced = StringUtils.replace("Hello World", "World", "Java");
String noSpace = StringUtils.removeWhitespace("a b c");

// Type checks and conversions
boolean numeric = StringUtils.isNumeric("12345");
boolean number = StringUtils.isNumber("12.34");
String capitalized = StringUtils.capitalize("hello");

// Convert between strings and lists
List<String> list = StringUtils.splitToList("a,b,c", ",");
List<Integer> intList = StringUtils.stringToIntegerList("1,2,3", ",");
String text = StringUtils.listToString(list, ",");
```

#### Date and Time Utility

`DateUtils` works with `LocalDate` / `LocalDateTime`, while `DateUtil` works with `java.util.Date`:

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

// Internet standard time
Date internetTime = InternetTimeUtils.getInternetTime();
String internetText = InternetTimeUtils.getFormattedInternetTime("yyyy-MM-dd HH:mm:ss");
```

#### File Utility

```java
// Directories and file I/O
FileUtils.mkdirs("D:/test");
FileUtils.writeFile("D:/test/test.txt", "Hello World");
String content = FileUtils.readFile("D:/test/test.txt");
boolean exists = FileUtils.exists("D:/test/test.txt");

// List files (second argument: recursive)
List<String> files = FileUtils.listFiles("D:/test", true);

// Download a file to a directory; returns the saved path (or null on failure)
String savePath = DownloadUtil.download("https://example.com/file.zip", "D:/downloads");

// Download directly as a byte array
byte[] data = SimpleDownloadUtil.downloadAsByteArray("https://example.com/file.zip");
```

#### Annotation Utility

```java
// Get an annotation on a class
MyAnnotation annotation = AnnotationUtils.getClassAnnotation(MyClass.class, MyAnnotation.class);

// Get an annotation on a method
Method method = MyClass.class.getMethod("method");
MyAnnotation methodAnnotation = AnnotationUtils.getMethodAnnotation(method, MyAnnotation.class);

// Get an annotation on a field
Field field = MyClass.class.getDeclaredField("name");
MyAnnotation fieldAnnotation = AnnotationUtils.getFieldAnnotation(field, MyAnnotation.class);

// Batch lookup of annotated methods / fields
List<Method> methods = AnnotationUtils.getMethodsWithAnnotation(MyClass.class, MyAnnotation.class);
List<Field> fields = AnnotationUtils.getFieldsWithAnnotation(MyClass.class, MyAnnotation.class);
```

#### Bean Conversion Utility

`BeanConvertUtils` converts between Entity / DTO / VO, while `BeanUtils` converts between beans and maps:

```java
// Entity -> VO
TargetBean target = BeanConvertUtils.entityToVO(source, TargetBean.class);

// Batch conversion
List<TargetBean> targetList = BeanConvertUtils.entityListToVOList(sourceList, TargetBean.class);

// Other directions: voToEntity, dtoToEntity, entityToDTO, dtoToVO, voToDTO and their List versions

// Bean <-> Map
Map<String, Object> map = BeanUtils.beanToMap(source);
TargetBean bean = BeanUtils.mapToBean(map, TargetBean.class);

// Copy properties by name
TargetBean copied = BeanUtils.copyBean(source, TargetBean.class);
```

#### Configuration File Processing

`PropertiesUtils` loads, saves, and reads typed values from Properties:

```java
// Load from classpath
Properties props = PropertiesUtils.loadFromClassPath("config.properties");

// Load from file system
Properties fileProps = PropertiesUtils.loadFromFileSystem("D:/config.properties");

// Read typed values
String value = PropertiesUtils.getString(props, "key");
Integer port = PropertiesUtils.getInteger(props, "port", 8080);
Long timeout = PropertiesUtils.getLong(props, "timeout", 30000L);
Boolean enabled = PropertiesUtils.getBoolean(props, "enabled", false);
Double rate = PropertiesUtils.getDouble(props, "rate", 0.5);

// Save
PropertiesUtils.saveToFileSystem(props, "D:/config.properties");
```

#### Freemarker Template

> Add `org.freemarker:freemarker` yourself.

```java
// Get default configuration
Configuration defaultConfig = FreemarkerUtils.getDefaultConfiguration();

// Create custom configuration
Properties properties = new Properties();
properties.setProperty("template_update_delay", "1000");
Configuration customConfig = FreemarkerUtils.createConfiguration(properties);

// Template data
Map<String, Object> data = new HashMap<>();
data.put("name", "Zhang San");
data.put("age", 30);
data.put("city", "Beijing");

// Render string template
String templateContent = "Hello, ${name}! You are ${age} years old and from ${city}.";
String result = FreemarkerUtils.renderTemplate(templateContent, data);

// Render string template with custom configuration
String customResult = FreemarkerUtils.renderTemplate(templateContent, data, customConfig);

// Render file template
String templatePath = "D:/templates/welcome.ftl";
String fileResult = FreemarkerUtils.renderFileTemplate(templatePath, data);
String customFileResult = FreemarkerUtils.renderFileTemplate(templatePath, data, customConfig);

// Render string template to file
FreemarkerUtils.renderTemplateToFile(templateContent, data, "D:/output.txt");

// Render file template to file
FreemarkerUtils.renderFileTemplateToFile(templatePath, data, "D:/output.txt");

// Render file template to output stream
ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
FreemarkerUtils.renderFileTemplateToStream(templatePath, data, outputStream);
String streamResult = outputStream.toString(FreemarkerUtils.DEFAULT_ENCODING);
```

#### ID Generation

`IdGenerator` provides UUID, Snowflake, timestamp, increment, and random IDs; `DateIdTool` provides date-based trend-incrementing IDs:

```java
// UUID (with hyphens)
String uuid = IdGenerator.generateUUID();

// UUID (without hyphens)
String simpleUuid = IdGenerator.generateUUIDWithoutDash();

// Snowflake ID
long snowflakeId = IdGenerator.getInstance().generateSnowflakeId();

// Timestamp ID (milliseconds / seconds)
long timestampId = IdGenerator.generateTimestampId();
long timestampSecondId = IdGenerator.generateTimestampSecondId();

// Increment ID
long incrementId = IdGenerator.generateIncrementId();
String prefixedId = IdGenerator.generateIncrementIdWithPrefix("USER_");

// Random ID of the specified length
String randomId = IdGenerator.generateRandomId(16);

// Date trend ID: yyyyMMdd + 8-digit incrementing number
String dateId = DateIdTool.generateId();

// With business type prefix: businessType + yyyyMMdd + 8-digit incrementing number
String orderId = DateIdTool.generateIdWithBusinessType("ORDER");
```

#### JWT Token

> The secret must be at least 256 bits (32 bytes), otherwise constructing `JwtUtils` throws `JOSEException`.

```java
String secretKey = "your_256_bit_secret_key_at_least_32_bytes";
JwtUtils jwtUtils = new JwtUtils(secretKey);

// Create a JWT token (valid for 1 hour)
Map<String, Object> claims = new HashMap<>();
claims.put("username", "Zhang San");
claims.put("roles", Arrays.asList("admin", "user"));

Date expiration = DateUtil.addHours(new Date(), 1);
String token = jwtUtils.createToken("123", claims, expiration);

// Validate the token (signature and expiration)
boolean valid = jwtUtils.validateToken(token);

// Read a custom claim
Object username = jwtUtils.getClaim(token, "username");

// Get expiration time
Date expirationTime = jwtUtils.getExpirationTime(token);
```

#### Logging Utility

`LogUtil` provides static logging helpers; using Lombok's `@Slf4j` is recommended for business code:

```java
// Using LogUtil
LogUtil.debug("Debug information");
LogUtil.info("Information log");
LogUtil.warn("Warning log");
LogUtil.error("Error log");
LogUtil.error("Operation failed", exception);

// Recommended: annotate the class with @Slf4j and use the log variable
// log.info("User {} logged in successfully, IP address: {}", "Zhang San", "192.168.1.1");
```

#### Email Utility

> Add JavaMail dependencies (`javax.mail-api`, `com.sun.mail:javax.mail`) yourself.

##### Sending Email

```java
String host = "smtp.example.com";
int port = 587;
String username = "your_email@example.com";
String password = "your_password";
String from = "your_email@example.com";
String to = "recipient@example.com";

// Send plain text email (the last argument enables SSL)
boolean sent = MailUtils.sendTextMail(host, port, username, password, from, to,
        "Test Email", "This is a test email", true);

// Send HTML email
boolean htmlSent = MailUtils.sendHtmlMail(host, port, username, password, from, to,
        "HTML Test Email", "<h1>Test Email</h1><p>This is an HTML format test email</p>", true);

// Send email with attachments
boolean attachmentSent = MailUtils.sendMailWithAttachments(host, port, username, password, from, to,
        "Test Email with Attachment", "This is a test email with an attachment",
        new File[]{new File("test.txt")}, true, false);
```

##### Reading and Searching Email

```java
// Connect to the mail server (POP3 or IMAP)
Store store = MailReaderUtils.connect(MailReaderUtils.ProtocolType.IMAP,
        "imap.example.com", 993, "your_email@example.com", "your_password", true);

// Open the folder and read the latest 10 emails
Folder folder = MailReaderUtils.getFolder(store, "INBOX");
List<MailReaderUtils.MailInfo> mails = MailReaderUtils.getMailList(folder, 10);
for (MailReaderUtils.MailInfo mail : mails) {
    System.out.println(mail.getSubject() + " - " + mail.getFrom() + " - " + mail.getSentDate());
}

// Read mail detail (body and attachments)
Message[] messages = folder.getMessages();
MailReaderUtils.MailDetail detail = MailReaderUtils.getMailDetail(messages[messages.length - 1]);
System.out.println("Text body: " + detail.getTextContent());
if (detail.getAttachments() != null && !detail.getAttachments().isEmpty()) {
    File saved = MailReaderUtils.downloadAttachment(detail.getAttachments().get(0), "D:/mail");
}

// Search emails (by subject keyword)
List<MailReaderUtils.MailInfo> searched = MailReaderUtils.searchMails(folder,
        new SubjectTerm("notice"), 10);

// Close the connection
MailReaderUtils.closeConnection(folder, store);
```

##### Deleting Email

```java
Store store = MailReaderUtils.connect(MailReaderUtils.ProtocolType.IMAP,
        "imap.example.com", 993, "your_email@example.com", "your_password", true);

Folder folder = MailDeleterUtils.openFolderForWrite(store, "INBOX");

// Delete by index, range, search term, or all
boolean deleted = MailDeleterUtils.deleteMessageByIndex(folder, 0);
int count = MailDeleterUtils.deleteMessagesBySearchTerm(folder, new SubjectTerm("advertisement"));
// int all = MailDeleterUtils.deleteAllMessages(folder);

// Close the folder and commit deletions (expunge=true)
MailDeleterUtils.closeFolder(folder, true);
```

#### URL Processing

`UrlUtils` provides URL encoding and decoding:

```java
// Encode / decode (UTF-8 by default)
String encoded = UrlUtils.encode("https://example.com/path?name=Zhang San&age=25");
String decoded = UrlUtils.decode(encoded);

// With a custom charset
String gbkEncoded = UrlUtils.encode("Zhang San", "GBK");
String gbkDecoded = UrlUtils.decode(gbkEncoded, "GBK");
```

### Qiniu Cloud Object Storage Utility

> Add `com.qiniu:qiniu-java-sdk` yourself.

#### Initialize Configuration

```java
QiniuConfig config = new QiniuConfig();
config.setAccessKey("your_access_key");
config.setSecretKey("your_secret_key");
config.setBucket("your_bucket");
config.setDomain("https://your_domain");
config.setRegion("z0"); // z0-East China, z1-North China, z2-South China, na0-North America, as0-Asia Pacific (default East China)
config.setUploadTimeout(30000); // Upload timeout in milliseconds
config.setDownloadExpire(3600); // Private download URL expiration in seconds

QiniuUtils qiniuUtils = new QiniuUtils(config);
```

#### File Upload

```java
// Upload from a local file, returns DefaultPutRet
DefaultPutRet putRet = qiniuUtils.uploadFile("D:/upload/test.jpg", "test.jpg");
System.out.println("Uploaded key: " + putRet.key + ", URL: " + qiniuUtils.getPublicUrl(putRet.key));

// Upload from a byte array
byte[] data = "Hello Qiniu".getBytes();
DefaultPutRet byteRet = qiniuUtils.uploadBytes(data, "hello.txt");

// Upload from an input stream (file size is required)
try (InputStream inputStream = new FileInputStream("D:/upload/test.jpg")) {
    DefaultPutRet streamRet = qiniuUtils.uploadStream(inputStream, "stream.jpg", new File("D:/upload/test.jpg").length());
}
```

#### Access URLs

```java
// Public URL
String publicUrl = qiniuUtils.getPublicUrl("test.jpg");

// Private URL (signed, uses downloadExpire by default)
String privateUrl = qiniuUtils.getPrivateUrl("test.jpg");

// Private URL with a custom expiration (seconds)
String customPrivateUrl = qiniuUtils.getPrivateUrl("test.jpg", 600);

// Upload tokens
String uploadToken = qiniuUtils.generateUploadToken();
String expiringToken = qiniuUtils.generateUploadToken(3600);
```

#### File Management

```java
// Delete file
boolean deleted = qiniuUtils.deleteFile("test.jpg");

// Rename (move within the same bucket)
boolean renamed = qiniuUtils.renameFile("test.jpg", "new_test.jpg");

// Copy file
boolean copied = qiniuUtils.copyFile("test.jpg", "copy_test.jpg");

// Move / copy to another bucket
boolean moved = qiniuUtils.moveFile("test.jpg", "target_bucket", "test.jpg");
boolean copiedToBucket = qiniuUtils.copyFile("test.jpg", "target_bucket", "test.jpg");
```

### Encryption and Decryption Utilities

#### AES Encryption and Decryption

> GCM mode (`encrypt` / `decrypt`) is recommended; it uses a random IV and provides integrity protection.

```java
// Generate a default 256-bit key
SecretKey key = AESUtil.generateKey();

// Encrypt / decrypt (GCM mode, Base64 ciphertext including IV)
String ciphertext = AESUtil.encrypt("Hello AES", key);
String plaintext = AESUtil.decrypt(ciphertext, key);

// Export / import key
String keyString = AESUtil.exportKey(key);
SecretKey restoredKey = AESUtil.importKeyFromString(keyString);

// Other modes
byte[] keyBytes = AESUtil.generateKeyBytes();
String ecbCipher = AESUtil.encryptWithECB("Hello AES", keyBytes);
String ecbPlain = AESUtil.decryptWithECB(ecbCipher, keyBytes);
```

#### RSA Encryption, Decryption, and Signing

```java
// Generate key pair (2048-bit by default)
KeyPair keyPair = RSAUtil.generateKeyPair();

// Encrypt with public key, decrypt with private key
String ciphertext = RSAUtil.encryptByPublicKey("Hello RSA", keyPair.getPublic());
String plaintext = RSAUtil.decryptByPrivateKey(ciphertext, keyPair.getPrivate());

// Sign with private key, verify with public key
String signature = RSAUtil.sign("Hello RSA", keyPair.getPrivate());
boolean verified = RSAUtil.verify("Hello RSA", keyPair.getPublic(), signature);

// Import / export keys (Base64)
String publicKeyStr = RSAUtil.exportPublicKey(keyPair.getPublic());
String privateKeyStr = RSAUtil.exportPrivateKey(keyPair.getPrivate());
PublicKey publicKey = RSAUtil.importPublicKey(publicKeyStr);
PrivateKey privateKey = RSAUtil.importPrivateKey(privateKeyStr);
```

#### Digest Algorithms

```java
// MD5 / SHA family (hex lowercase strings)
String md5 = DigestUtil.md5("Hello MD5");
String sha1 = DigestUtil.sha1("Hello SHA1");
String sha256 = DigestUtil.sha256("Hello SHA256");
String sha512 = DigestUtil.sha512("Hello SHA512");

// File digest
String fileMd5 = DigestUtil.md5File("D:/test.txt");

// HMAC
String hmac = DigestUtil.hmacSha256("Hello HMAC", "secret_key");
```

#### DSA Signing

```java
// Generate key pair (2048-bit by default)
KeyPair keyPair = DSAUtil.generateKeyPair();

// Sign and verify
String signature = DSAUtil.sign("Hello DSA", keyPair.getPrivate());
boolean verified = DSAUtil.verify("Hello DSA", keyPair.getPublic(), signature);
```

> `io.github.jukejuke.tool.crypto.SecureUtil` is marked `@Deprecated`; use `AESUtil`, `RSAUtil`, `DigestUtil`, and `DSAUtil` instead.

### System Utilities

#### Hosts File Management

> Modifying the system Hosts file usually requires administrator privileges.

```java
// Default OS Hosts file, or pass a custom path
HostsFileManager hostsFileManager = new HostsFileManager();

// Read the Hosts file
List<String> hosts = hostsFileManager.readHostsFile();

// Add / remove mappings
boolean added = hostsFileManager.addHostMapping("127.0.0.1", "example.local");
boolean removed = hostsFileManager.removeHostMapping("example.local");

// Look up mappings
String ip = hostsFileManager.findHostMapping("example.local");
Map<String, String> all = hostsFileManager.getAllHostMappings();

// Backup and restore
String backupPath = hostsFileManager.backupHostsFile();
hostsFileManager.restoreHostsFile(backupPath);
```

#### DNS and IP Resolution Utilities

```java
// Resolve an A record using a specific DNS server
List<String> ips = DnsResolver.resolveARecord("www.example.com", "8.8.8.8");

// DNS over HTTPS query (dohHost is the service hostname)
DoHQuery dohQuery = new DoHQuery();
List<String> dohIps = dohQuery.query("dns.alidns.com", "www.example.com", "A");

// DoH query through an HTTP proxy
DoHWithHttpProxy proxyDoh = new DoHWithHttpProxy();
List<String> proxyIps = proxyDoh.queryWithProxy("127.0.0.1", 7890,
        "dns.alidns.com", "www.example.com", "A");

// Resolve via dnsjava through a proxy
List<String> dnsJavaIps = ProxyDnsResolver.resolveViaDnsJava("www.example.com",
        "8.8.8.8", "127.0.0.1", 7890);

// Local DNS resolution
IPAddressResolver resolver = new IPAddressResolver();
List<String> addressList = resolver.getIpAddresses("www.example.com");
String firstIp = resolver.getFirstIpAddress("www.example.com");
boolean resolvable = resolver.isResolvable("www.example.com");

// Resolve domain IPs through a proxy
ProxyIPAddressResolver proxyResolver = new ProxyIPAddressResolver("127.0.0.1", 7890);
List<String> proxyAddressList = proxyResolver.getIpAddresses("www.example.com");
```

#### Process Management

```java
// Create a process manager for the current OS (taskkill on Windows, kill on Linux)
ProcessManager processManager = ProcessManagerFactory.createProcessManager(
        "C:/Windows/System32/notepad.exe", "notepad.exe");

// Start, check, restart, and stop
boolean started = processManager.start();
boolean running = processManager.isRunning();
processManager.restart();
boolean stopped = processManager.stop();

// Execute a command and return its output
String output = ProcessManagerFactory.executeCommand("echo hello");
```

### Database Tools

#### MySQL Utility (Static, Single Data Source)

> Add `mysql:mysql-connector-java` and `com.zaxxer:HikariCP` yourself.

```java
// Option 1: initialize from the default config file mysql-template.properties
MysqlUtils.init();

// Option 2: initialize from a classpath config file
MysqlUtils.init("mysql.properties");

// Option 3: initialize with a config object
MysqlConfig config = new MysqlConfig();
config.setUrl("jdbc:mysql://localhost:3306/test?useSSL=false&serverTimezone=Asia/Shanghai");
config.setUser("root");
config.setPass("password");
config.setShowSql(true);
config.setFormatSql(true);
config.setShowParams(true);
config.setMaximumPoolSize(10);
MysqlUtils.init(config);

// Update
int affectedRows = MysqlUtils.update("INSERT INTO users(name, age) VALUES (?, ?)", "Zhang San", 25);

// Query list
List<Map<String, Object>> users = MysqlUtils.selectList("SELECT * FROM users WHERE age > ?", 18);

// Query single row
Map<String, Object> user = MysqlUtils.selectOne("SELECT * FROM users WHERE id = ?", 1);

// Execute SQL read from a file / classpath resource
List<Map<String, Object>> fileResult = MysqlUtils.selectListFromFile("D:/sql/query.sql");
List<Map<String, Object>> resourceResult = MysqlUtils.selectListFromResource("sql/query.sql");
int updated = MysqlUtils.updateFromResource("sql/update.sql", 1);

// Shut down the connection pool
MysqlUtils.shutdown();
```

#### Multi-Data-Source Utility (Instance-Based)

`DatabaseConfig`, `DatabaseClient`, and `DatabaseManager` are instance-based and can manage multiple database connections at the same time.

```java
// Build configuration (or use new DatabaseConfig().loadFromClasspath("database.properties"))
DatabaseConfig config = DatabaseConfig.builder()
        .url("jdbc:mysql://localhost:3306/test?useSSL=false&serverTimezone=Asia/Shanghai")
        .user("root")
        .pass("password")
        .showSql(true)
        .formatSql(true)
        .showParams(true)
        .maximumPoolSize(10)
        .build();

// Create a database client
DatabaseClient client = new DatabaseClient(config);

int affectedRows = client.update("INSERT INTO users(name, age) VALUES (?, ?)", "Zhang San", 25);
List<Map<String, Object>> users = client.selectList("SELECT * FROM users WHERE age > ?", 18);
Map<String, Object> user = client.selectOne("SELECT * FROM users WHERE id = ?", 1);

// Close the client connection pool
client.close();

// Multi-data-source management
DatabaseManager manager = new DatabaseManager();
manager.register("main", config);
manager.register("report", new DatabaseClient("jdbc:mysql://localhost:3306/report", "root", "password"));

DatabaseClient mainClient = manager.get("main");
Set<String> names = manager.names();

manager.close("report");
manager.closeAll();
```

`DatabaseConfig` can also load from a properties file. Supported keys: `url`, `user`, `pass`, `showSql`, `formatSql`, `showParams`, `sqlLevel`, `minimumIdle`, `maximumPoolSize`, `connectionTimeout`, `idleTimeout`, `maxLifetime`, `connectionTestQuery`, `connectionTestOnBorrow`.

### Image Processing Utility

Provides image compression and resizing:

```java
// Compress image (keep dimensions, default quality 0.8)
boolean success = ImageUtils.compressImage("input.jpg", "output.jpg");

// Custom quality
boolean success2 = ImageUtils.compressImage("input.jpg", "output.jpg", 0.7f);

// Custom max width (proportional scaling)
boolean success3 = ImageUtils.compressImage("input.jpg", "output.jpg", 0.8f, 1920);

// Custom max width and height
boolean success4 = ImageUtils.compressImage("input.jpg", "output.jpg", 0.8f, 1920, 1080);

// Compress to a target size (KB)
boolean success5 = ImageUtils.compressImageToSize("input.jpg", "output.jpg", 500);
```

### Math Utilities

Provides `BigDecimalMath` plus wrapper-type utilities `DoubleMath`, `FloatMath`, `IntegerMath`, and `LongMath`:

```java
BigDecimal a = new BigDecimal("10.5");
BigDecimal b = new BigDecimal("3.2");

// Arithmetic
BigDecimal sum = BigDecimalMath.add(a, b);
BigDecimal diff = BigDecimalMath.subtract(a, b);
BigDecimal product = BigDecimalMath.multiply(a, b);
BigDecimal quotient = BigDecimalMath.divide(a, b);
BigDecimal quotient2 = BigDecimalMath.divide(a, b, 4);
BigDecimal remainder = BigDecimalMath.remainder(a, b);

// Comparisons
boolean greater = BigDecimalMath.greaterThan(a, b);
boolean less = BigDecimalMath.lessThan(a, b);
boolean equal = BigDecimalMath.equals(a, b);

// Rounding, max/min, power
BigDecimal rounded = BigDecimalMath.round(a, 2);
BigDecimal max = BigDecimalMath.max(a, b);
BigDecimal min = BigDecimalMath.min(a, b);
BigDecimal pow = BigDecimalMath.pow(a, 2);

// Conversions
BigDecimal bd = BigDecimalMath.toBigDecimal("123.45");
int intValue = BigDecimalMath.toInt(bd);
double doubleValue = BigDecimalMath.toDouble(bd);
String plain = BigDecimalMath.toPlainString(bd);

// Wrapper-type utilities
Double d = DoubleMath.add(0.1, 0.2);
Integer i = IntegerMath.multiply(3, 4);
```

### ZIP Compression Utility

Provides compression and decompression for files and directories:

```java
// Compress a single file
boolean success = ZipUtils.zipFile("file.txt", "file.zip");

// Compress a directory
boolean success2 = ZipUtils.zipDirectory("documents/", "documents.zip");

// Compress multiple files or directories
String[] sources = {"file1.txt", "file2.txt", "images/"};
boolean success3 = ZipUtils.zipFiles(sources, "archive.zip");

// Extract a ZIP file
boolean success4 = ZipUtils.unzip("archive.zip", "dest/");

// Custom charset (useful for non-ASCII file names)
boolean success5 = ZipUtils.zipFile("file.txt", "file.zip", StandardCharsets.UTF_8);
boolean success6 = ZipUtils.unzip("archive.zip", "dest/", StandardCharsets.UTF_8);
```

### License Management

#### Hardware Information

```java
// Hardware information
String hardwareId = HardwareUtils.generateHardwareId();
String cpuSerial = HardwareUtils.getCpuSerial();
String diskSerial = HardwareUtils.getHardDiskSerial();
List<String> macAddresses = HardwareUtils.getMacAddresses();
String firstMac = HardwareUtils.getFirstMacAddress();
String osName = HardwareUtils.getOsName();
```

#### License Generation and Verification

> When using HMAC, the secret must be at least 256 bits (32 bytes); you can also construct `LicenseUtils` with RSA keys.

```java
String secret = "your_256_bit_secret_key_at_least_32_bytes";
LicenseUtils licenseUtils = new LicenseUtils(secret);

// Build license information
LicenseInfo licenseInfo = new LicenseInfo();
licenseInfo.setProductName("MyApp");
licenseInfo.setProductVersion("1.0.0");
licenseInfo.setLicensee("Some Company");
licenseInfo.setHardwareId(HardwareUtils.generateHardwareId());
licenseInfo.setExpirationDate(DateUtil.addDays(new Date(), 365)); // Valid for 365 days

// Generate license code
String licenseCode = licenseUtils.generateLicense(licenseInfo);

// Validate license code
boolean valid = licenseUtils.validateLicense(licenseCode);

// Parse license information
LicenseInfo parsed = licenseUtils.parseLicense(licenseCode);

// Check hardware binding, feature flags, and expiration
boolean hardwareMatched = licenseUtils.validateHardwareBinding(licenseCode, HardwareUtils.generateHardwareId());
boolean hasFeature = licenseUtils.hasFeature(licenseCode, "report");
Date expirationDate = licenseUtils.getExpirationTime(licenseCode);

// Generate a simple license
String simpleLicense = licenseUtils.generateSimpleLicense("MyApp", "Some Company", DateUtil.addDays(new Date(), 30));
```

### API Response Wrapper

> The unified response wrapper lives in `io.github.jukejuke.api`; `ApiResponse`, `ResponseStatus`, and `ResponseUtils` in `io.github.jukejuke.tool.response` are marked `@Deprecated`. Use the `api` package instead.

#### Unified Response Result

```java
// Success response
ApiResponse<String> successResponse = ApiResponse.success("Operation successful");
ApiResponse<Void> emptyResponse = ApiResponse.success();

// Failure response
ApiResponse<String> failResponse = ApiResponse.fail(ApiCode.INTERNAL_SERVER_ERROR, "Operation failed");
ApiResponse<String> failByCode = ApiResponse.fail(ApiCode.BAD_REQUEST);
ApiResponse<String> failCustom = ApiResponse.fail(500, "Custom error");

// Response with data
User user = new User(1, "Zhang San", 25, "zhangsan@example.com");
ApiResponse<User> dataResponse = ApiResponse.success(user);

// Access fields
System.out.println(dataResponse.getCode());
System.out.println(dataResponse.getMessage());
System.out.println(dataResponse.getData());
```

#### Pagination Request and Response

```java
// Pagination request
PageRequest pageRequest = PageRequest.of(1, 10);
int offset = pageRequest.getOffset();
PageRequest sortedRequest = PageRequest.of(1, 20, "create_time", "DESC");

// Pagination response
List<User> userList = new ArrayList<>();
userList.add(new User(1, "Zhang San", 25, "zhangsan@example.com"));
userList.add(new User(2, "Li Si", 30, "lisi@example.com"));

PageResponse<User> pageResponse = PageResponse.of(100, 10, 1, userList);
System.out.println("Total records: " + pageResponse.getTotal());
System.out.println("Page size: " + pageResponse.getPageSize());
System.out.println("Current page: " + pageResponse.getPageNum());
System.out.println("Total pages: " + pageResponse.getPages());
System.out.println("Data list: " + pageResponse.getList());

// Wrap in ApiResponse
ApiResponse<PageResponse<User>> wrapped = pageResponse.toApiResponse();
```

## Project Structure

### Core Modules

- **Geocoding Service**: `src/main/java/io/github/jukejuke/map/`
  - Amap: `amap/` directory (POI search in `amap/poi2/`)
  - Tianditu: `tianditu/` directory
  - Local coordinate conversion: `util/` directory

- **WeCom API**: `src/main/java/io/github/jukejuke/wecom/`
  - Access token: `auth/` directory
  - Customer service (kf): `kf/` directory

- **General Utilities**: `src/main/java/io/github/jukejuke/tool/`
  - Annotation utility: `annotation/` directory
  - Bean conversion utility: `bean/` directory
  - Configuration file processing: `config/` directory
  - Encryption and decryption utility: `crypto/` directory (`aes/`, `rsa/`, `digest/`, `dsa/`)
  - Database tools: `database/` directory
  - Date and time processing: `date/` directory
  - DNS resolution utility: `dns/` directory
  - Excel utility: `excel/` directory
  - Process management: `exec/` directory
  - File operations: `file/` directory
  - Freemarker template: `freemarker/` directory
  - HTTP request: `http/` directory
  - ID generation: `id/` directory
  - Image processing: `image/` directory
  - IP resolution: `ip/` directory
  - JWT token: `jwt/` directory
  - License management: `license/` directory
  - Logging utility: `log/` directory
  - Email utility: `mail/` directory
  - Math calculation: `math/` directory
  - MySQL utility: `mysql/` directory
  - Response wrapper (deprecated): `response/` directory
  - String processing: `string/` directory
  - URL processing: `url/` directory
  - ZIP compression: `zip/` directory

- **Qiniu Cloud Object Storage**: `src/main/java/io/github/jukejuke/qiniu/`

- **API Response Wrapper**: `src/main/java/io/github/jukejuke/api/`

### Test Module

- **Test Code**: `src/test/java/io/github/jukejuke/`
  - Contains test cases and example code for each module (some `*Example` classes provide `main` method demos)

## FAQ and Solutions

### Geocoding Service

**Problem**: Error message returned when calling geocoding service

**Solution**:
1. Check if API key is correct
2. Check if network connection is normal
3. Check if request parameters meet API requirements
4. Inspect `status` and `info` / `msg` fields in the response for error details

### Excel Utility

**Problem**: Memory overflow when exporting large amounts of data

**Solution**: Use streaming export methods `exportWithAnnotationStreaming` or `exportWithStream`. These methods use SXSSFWorkbook, which writes data to temporary files to avoid memory overflow.

**Problem**: `NoClassDefFoundError: org/apache/poi/...`

**Solution**: POI is declared as `provided`; add `poi` and `poi-ooxml` to your project.

### HTTP Utility

**Problem**: HTTP request timeout

**Solution**:
1. Check if network connection is normal
2. Check if target server is accessible
3. Note that `HttpUtil` disables JVM-wide SSL verification for `HttpsURLConnection` defaults internally. If your production environment requires TLS verification, use OkHttp directly instead

### WeCom API

**Problem**: API call returns an error code

**Solution**:
1. Verify `corpId` and `corpSecret`, and ensure `access_token` is not expired
2. Check that the application has permission for the API
3. Inspect `errcode` and `errmsg` in the response

### Database Tools

**Problem**: `NoClassDefFoundError: com/zaxxer/hikari/HikariDataSource`

**Solution**: Add `mysql:mysql-connector-java` and `com.zaxxer:HikariCP` to your project.

### Qiniu Cloud Utility

**Problem**: File upload failed

**Solution**:
1. Check if Qiniu Cloud configuration is correct (Access Key, Secret Key, Bucket, Region, etc.)
2. Check if network connection is normal
3. Check if file exists and is readable
4. Refer to Qiniu Cloud documentation for error codes

## Summary

JK Tool is a feature-rich Java utility library providing geocoding services, coordinate conversion, WeCom APIs, general utilities, Qiniu Cloud object storage tools, encryption and decryption tools, system utilities, database tools, and API response wrappers. This project is designed to be simple and easy to use, suitable for various Java application scenarios.

Through this documentation, you should have an understanding of JK Tool's main features and usage methods. If you encounter any problems during use, please refer to the FAQ and Solutions section, or check the project's test code and example code.

## License

This project follows the Apache 2.0 License. For details, please refer to the [LICENSE](LICENSE) file.

## Contribution

Welcome to contribute code to this project. Please follow these steps:

1. Fork this project
2. Create a new branch
3. Submit a Pull Request

## Contact

If you have any questions or suggestions, please contact us through:

- GitHub: [https://github.com/jukejuke/jk-tool](https://github.com/jukejuke/jk-tool)
