package io.github.jukejuke.tool.database;

import io.github.jukejuke.tool.config.PropertiesUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.util.Properties;

/**
 * 数据库连接配置类（实例化，非static）
 * 用于描述单个数据源的连接信息与日志/连接池配置
 * 字段与默认值对齐 {@code io.github.jukejuke.tool.mysql.MysqlConfig}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatabaseConfig {

    /**
     * 数据库连接URL
     */
    private String url;

    /**
     * 数据库用户名
     */
    private String user;

    /**
     * 数据库密码
     */
    private String pass;

    /**
     * 是否在日志中显示执行的SQL，默认true
     */
    @Builder.Default
    private boolean showSql = true;

    /**
     * 是否格式化显示的SQL，默认false
     */
    @Builder.Default
    private boolean formatSql = false;

    /**
     * 是否显示SQL参数，默认true
     */
    @Builder.Default
    private boolean showParams = true;

    /**
     * 打印SQL的日志等级，默认debug
     * 可选值：debug, info, warn, error
     */
    @Builder.Default
    private String sqlLevel = "debug";

    /**
     * 最小空闲连接数，默认5
     */
    @Builder.Default
    private int minimumIdle = 5;

    /**
     * 最大连接数，默认10
     */
    @Builder.Default
    private int maximumPoolSize = 10;

    /**
     * 连接超时时间（毫秒），默认30000
     */
    @Builder.Default
    private long connectionTimeout = 30000;

    /**
     * 空闲连接超时时间（毫秒），默认600000
     */
    @Builder.Default
    private long idleTimeout = 600000;

    /**
     * 连接最大生存时间（毫秒），默认1800000
     */
    @Builder.Default
    private long maxLifetime = 1800000;

    /**
     * 连接测试查询SQL，默认SELECT 1
     */
    @Builder.Default
    private String connectionTestQuery = "SELECT 1";

    /**
     * 是否在获取连接时测试连接有效性，默认true
     */
    @Builder.Default
    private boolean connectionTestOnBorrow = true;

    /**
     * 从classpath下的properties文件加载配置并填充当前实例
     * @param configFilePath 类路径下的配置文件路径，如 "database-template.properties"
     * @return 当前实例，便于链式调用
     * @throws IOException 读取配置文件时发生异常
     */
    public DatabaseConfig loadFromClasspath(String configFilePath) throws IOException {
        return load(PropertiesUtils.loadFromClassPath(configFilePath));
    }

    /**
     * 从文件系统加载properties配置文件并填充当前实例
     * @param configFilePath 文件系统的绝对路径，如 "D:/database.properties"
     * @return 当前实例，便于链式调用
     * @throws IOException 读取配置文件时发生异常
     */
    public DatabaseConfig loadFromFileSystem(String configFilePath) throws IOException {
        return load(PropertiesUtils.loadFromFileSystem(configFilePath));
    }

    /**
     * 将properties中的配置解析并填充到当前实例，缺失键使用默认值
     * @param properties Properties对象
     * @return 当前实例，便于链式调用
     */
    private DatabaseConfig load(Properties properties) {
        this.url = PropertiesUtils.getString(properties, "url");
        this.user = PropertiesUtils.getString(properties, "user");
        this.pass = PropertiesUtils.getString(properties, "pass");
        this.showSql = PropertiesUtils.getBoolean(properties, "showSql", true);
        this.formatSql = PropertiesUtils.getBoolean(properties, "formatSql", false);
        this.showParams = PropertiesUtils.getBoolean(properties, "showParams", true);
        this.sqlLevel = PropertiesUtils.getString(properties, "sqlLevel", "debug");
        this.minimumIdle = PropertiesUtils.getInteger(properties, "minimumIdle", 5);
        this.maximumPoolSize = PropertiesUtils.getInteger(properties, "maximumPoolSize", 10);
        this.connectionTimeout = PropertiesUtils.getLong(properties, "connectionTimeout", 30000L);
        this.idleTimeout = PropertiesUtils.getLong(properties, "idleTimeout", 600000L);
        this.maxLifetime = PropertiesUtils.getLong(properties, "maxLifetime", 1800000L);
        this.connectionTestQuery = PropertiesUtils.getString(properties, "connectionTestQuery", "SELECT 1");
        this.connectionTestOnBorrow = PropertiesUtils.getBoolean(properties, "connectionTestOnBorrow", true);
        return this;
    }
}