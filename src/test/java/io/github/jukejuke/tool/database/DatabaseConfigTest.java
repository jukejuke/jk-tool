package io.github.jukejuke.tool.database;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DatabaseConfig测试类
 * 验证配置类的构建、默认值和属性加载功能
 */
class DatabaseConfigTest {

    private static final String H2_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private static final String H2_USER = "sa";
    private static final String H2_PASS = "";

    @Test
    void testDefaultValues() {
        DatabaseConfig config = new DatabaseConfig();
        assertNull(config.getUrl());
        assertNull(config.getUser());
        assertNull(config.getPass());
        assertTrue(config.isShowSql());
        assertFalse(config.isFormatSql());
        assertTrue(config.isShowParams());
        assertEquals("debug", config.getSqlLevel());
        assertEquals(5, config.getMinimumIdle());
        assertEquals(10, config.getMaximumPoolSize());
        assertEquals(30000L, config.getConnectionTimeout());
        assertEquals(600000L, config.getIdleTimeout());
        assertEquals(1800000L, config.getMaxLifetime());
        assertEquals("SELECT 1", config.getConnectionTestQuery());
        assertTrue(config.isConnectionTestOnBorrow());
    }

    @Test
    void testBuilderPattern() {
        DatabaseConfig config = DatabaseConfig.builder()
                .url(H2_URL)
                .user(H2_USER)
                .pass(H2_PASS)
                .showSql(false)
                .formatSql(true)
                .showParams(false)
                .sqlLevel("info")
                .minimumIdle(2)
                .maximumPoolSize(5)
                .connectionTimeout(10000L)
                .idleTimeout(300000L)
                .maxLifetime(900000L)
                .connectionTestQuery("SELECT 1 FROM DUAL")
                .connectionTestOnBorrow(false)
                .build();

        assertEquals(H2_URL, config.getUrl());
        assertEquals(H2_USER, config.getUser());
        assertEquals(H2_PASS, config.getPass());
        assertFalse(config.isShowSql());
        assertTrue(config.isFormatSql());
        assertFalse(config.isShowParams());
        assertEquals("info", config.getSqlLevel());
        assertEquals(2, config.getMinimumIdle());
        assertEquals(5, config.getMaximumPoolSize());
        assertEquals(10000L, config.getConnectionTimeout());
        assertEquals(300000L, config.getIdleTimeout());
        assertEquals(900000L, config.getMaxLifetime());
        assertEquals("SELECT 1 FROM DUAL", config.getConnectionTestQuery());
        assertFalse(config.isConnectionTestOnBorrow());
    }

    @Test
    void testAllArgsConstructor() {
        DatabaseConfig config = new DatabaseConfig(
                H2_URL, H2_USER, H2_PASS,
                true, false, true, "debug",
                5, 10, 30000L, 600000L, 1800000L,
                "SELECT 1", true);
        assertEquals(H2_URL, config.getUrl());
        assertEquals(H2_USER, config.getUser());
        assertEquals(H2_PASS, config.getPass());
    }

    @Test
    void testSettersAndGetters() {
        DatabaseConfig config = new DatabaseConfig();
        config.setUrl(H2_URL);
        config.setUser(H2_USER);
        config.setPass(H2_PASS);
        config.setShowSql(false);
        config.setFormatSql(true);
        config.setShowParams(false);
        config.setSqlLevel("warn");
        config.setMinimumIdle(3);
        config.setMaximumPoolSize(8);
        config.setConnectionTimeout(15000L);
        config.setIdleTimeout(450000L);
        config.setMaxLifetime(1200000L);
        config.setConnectionTestQuery("SELECT 2");
        config.setConnectionTestOnBorrow(false);

        assertEquals(H2_URL, config.getUrl());
        assertEquals(H2_USER, config.getUser());
        assertEquals(H2_PASS, config.getPass());
        assertFalse(config.isShowSql());
        assertTrue(config.isFormatSql());
        assertFalse(config.isShowParams());
        assertEquals("warn", config.getSqlLevel());
        assertEquals(3, config.getMinimumIdle());
        assertEquals(8, config.getMaximumPoolSize());
        assertEquals(15000L, config.getConnectionTimeout());
        assertEquals(450000L, config.getIdleTimeout());
        assertEquals(1200000L, config.getMaxLifetime());
        assertEquals("SELECT 2", config.getConnectionTestQuery());
        assertFalse(config.isConnectionTestOnBorrow());
    }

    @Test
    void testLoadFromClasspath() throws IOException {
        DatabaseConfig config = new DatabaseConfig();
        config.loadFromClasspath("test-mysql.properties");

        assertEquals("jdbc:mysql://192.168.0.26:3306/tool?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8", config.getUrl());
        assertEquals("root", config.getUser());
        assertEquals("123", config.getPass());
        assertTrue(config.isShowSql());
        assertFalse(config.isFormatSql());
        assertTrue(config.isShowParams());
        assertEquals("info", config.getSqlLevel());
        assertEquals(2, config.getMinimumIdle());
        assertEquals(5, config.getMaximumPoolSize());
        assertEquals(30000L, config.getConnectionTimeout());
        assertEquals(600000L, config.getIdleTimeout());
        assertEquals(1800000L, config.getMaxLifetime());
        assertEquals("SELECT 1", config.getConnectionTestQuery());
        assertTrue(config.isConnectionTestOnBorrow());
    }

    @Test
    void testLoadFromFileSystem(@TempDir Path tempDir) throws IOException {
        Properties props = new Properties();
        props.setProperty("url", H2_URL);
        props.setProperty("user", H2_USER);
        props.setProperty("pass", H2_PASS);
        props.setProperty("showSql", "false");
        props.setProperty("formatSql", "true");
        props.setProperty("sqlLevel", "error");
        props.setProperty("minimumIdle", "1");
        props.setProperty("maximumPoolSize", "3");

        java.nio.file.Path configFile = tempDir.resolve("test-config.properties");
        try (java.io.OutputStream os = java.nio.file.Files.newOutputStream(configFile)) {
            props.store(os, "Test Config");
        }

        DatabaseConfig config = new DatabaseConfig();
        config.loadFromFileSystem(configFile.toAbsolutePath().toString());

        assertEquals(H2_URL, config.getUrl());
        assertEquals(H2_USER, config.getUser());
        assertEquals(H2_PASS, config.getPass());
        assertFalse(config.isShowSql());
        assertTrue(config.isFormatSql());
        assertEquals("error", config.getSqlLevel());
        assertEquals(1, config.getMinimumIdle());
        assertEquals(3, config.getMaximumPoolSize());
    }

    @Test
    void testLoadWithMissingProperties() throws IOException {
        Properties props = new Properties();
        props.setProperty("url", H2_URL);

        java.nio.file.Path configFile = java.nio.file.Files.createTempFile("test-missing", ".properties");
        try (java.io.OutputStream os = java.nio.file.Files.newOutputStream(configFile)) {
            props.store(os, "Partial Config");
        }

        DatabaseConfig config = new DatabaseConfig();
        config.loadFromFileSystem(configFile.toAbsolutePath().toString());

        assertEquals(H2_URL, config.getUrl());
        assertNull(config.getUser());
        assertNull(config.getPass());
        assertTrue(config.isShowSql());
        assertEquals(5, config.getMinimumIdle());
        assertEquals(10, config.getMaximumPoolSize());

        java.nio.file.Files.deleteIfExists(configFile);
    }

    @Test
    void testChainableReturn() throws IOException {
        DatabaseConfig config = new DatabaseConfig();
        DatabaseConfig result = config.loadFromClasspath("test-mysql.properties");
        assertSame(config, result);
    }
}
