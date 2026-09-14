package io.github.jukejuke.tool.database;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DatabaseClient测试类
 * 使用H2内存数据库验证实例化客户端与多数据源管理
 */
class DatabaseClientTest {

    private static final String H2_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private static final String H2_USER = "sa";
    private static final String H2_PASS = "";

    private DatabaseClient client;

    @BeforeEach
    void setUp() throws SQLException {
        DatabaseConfig config = DatabaseConfig.builder()
                .url(H2_URL)
                .user(H2_USER)
                .pass(H2_PASS)
                .build();
        client = new DatabaseClient(config);
        client.update("CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "name VARCHAR(100) NOT NULL," +
                "age INT," +
                "email VARCHAR(100))");
        client.update("TRUNCATE TABLE users");
    }

    @AfterEach
    void tearDown() {
        if (client != null && !client.isClosed()) {
            client.close();
        }
    }

    @Test
    void testUpdateAndSelect() throws SQLException {
        int result = client.update(
                "INSERT INTO users (name, age, email) VALUES (?, ?, ?)",
                "张三", 25, "zhangsan@example.com");
        assertEquals(1, result);

        List<Map<String, Object>> users = client.selectList("SELECT * FROM users ORDER BY id");
        assertNotNull(users);
        assertEquals(1, users.size());
        assertEquals("张三", users.get(0).get("NAME"));
        assertEquals(25, users.get(0).get("AGE"));

        Map<String, Object> user = client.selectOne("SELECT * FROM users WHERE name = ?", "张三");
        assertNotNull(user);
        assertEquals("张三", user.get("NAME"));
    }

    @Test
    void testSelectOneNotFound() throws SQLException {
        Map<String, Object> user = client.selectOne("SELECT * FROM users WHERE name = ?", "不存在");
        assertNull(user);
    }

    @Test
    void testClose() {
        client.close();
        assertTrue(client.isClosed());
        assertThrows(IllegalStateException.class, client::getConnection);
    }

    @Test
    void testNullConfig() {
        assertThrows(IllegalArgumentException.class, () -> new DatabaseClient((DatabaseConfig) null));
    }

    @Test
    void testMultipleDataSources() throws SQLException {
        DatabaseManager manager = new DatabaseManager();

        DatabaseConfig config1 = DatabaseConfig.builder()
                .url("jdbc:h2:mem:db1;DB_CLOSE_DELAY=-1").user(H2_USER).pass(H2_PASS).build();
        DatabaseConfig config2 = DatabaseConfig.builder()
                .url("jdbc:h2:mem:db2;DB_CLOSE_DELAY=-1").user(H2_USER).pass(H2_PASS).build();

        DatabaseClient client1 = manager.register("db1", config1);
        DatabaseClient client2 = manager.register("db2", config2);

        client1.update("CREATE TABLE t (id INT PRIMARY KEY, val VARCHAR(50))");
        client2.update("CREATE TABLE t (id INT PRIMARY KEY, val VARCHAR(50))");

        client1.update("INSERT INTO t (id, val) VALUES (?, ?)", 1, "db1-value");
        client2.update("INSERT INTO t (id, val) VALUES (?, ?)", 1, "db2-value");

        assertEquals("db1-value", client1.selectOne("SELECT val FROM t WHERE id = ?", 1).get("VAL"));
        assertEquals("db2-value", client2.selectOne("SELECT val FROM t WHERE id = ?", 1).get("VAL"));

        assertEquals(2, manager.names().size());
        assertTrue(manager.contains("db1"));
        assertSame(client1, manager.get("db1"));

        manager.closeAll();
        assertTrue(client1.isClosed());
        assertTrue(client2.isClosed());
    }

    @Test
    void testWriteSqlToFile(@TempDir Path tempDir) throws IOException {
        String testSql = "SELECT * FROM test WHERE id = ?";
        File tempFile = tempDir.resolve("test.sql").toFile();

        client.writeSqlToFile(testSql, tempFile.getAbsolutePath());

        String readBack = client.readSqlFromFile(tempFile.getAbsolutePath());
        assertEquals(testSql, readBack);
    }

    @Test
    void testWriteSqlToFileAppend(@TempDir Path tempDir) throws IOException {
        String sql1 = "SELECT * FROM table1;";
        String sql2 = "SELECT * FROM table2;";
        File tempFile = tempDir.resolve("test_append.sql").toFile();

        client.writeSqlToFile(sql1, tempFile.getAbsolutePath());
        client.writeSqlToFile(sql2, tempFile.getAbsolutePath(), true);

        String content = client.readSqlFromFile(tempFile.getAbsolutePath());
        assertTrue(content.contains(sql1));
        assertTrue(content.contains(sql2));
    }

    @Test
    void testReadSqlFromFile(@TempDir Path tempDir) throws IOException {
        String sqlContent = "SELECT * FROM users ORDER BY id";
        File tempFile = tempDir.resolve("test_read.sql").toFile();
        java.nio.file.Files.writeString(tempFile.toPath(), sqlContent, StandardCharsets.UTF_8);

        String sql = client.readSqlFromFile(tempFile.getAbsolutePath());
        assertEquals(sqlContent, sql);
    }

    @Test
    void testReadSqlFromFileWithCharset(@TempDir Path tempDir) throws IOException {
        String sqlContent = "SELECT * FROM users WHERE name = '张三'";
        File tempFile = tempDir.resolve("test_charset.sql").toFile();
        java.nio.file.Files.writeString(tempFile.toPath(), sqlContent, StandardCharsets.UTF_8);

        String sql = client.readSqlFromFile(tempFile.getAbsolutePath(), StandardCharsets.UTF_8);
        assertEquals(sqlContent, sql);
    }

    @Test
    void testReadSqlFromInvalidFile() {
        assertThrows(IOException.class, () -> {
            client.readSqlFromFile("non_existent_file.sql");
        });
    }

    @Test
    void testReadSqlFromResource() throws IOException {
        String sql = client.readSqlFromResource("test_select_users.sql");
        assertNotNull(sql);
        assertTrue(sql.contains("SELECT * FROM users"));
    }

    @Test
    void testReadSqlFromResourceWithCharset() throws IOException {
        String sql = client.readSqlFromResource("test_select_users.sql", StandardCharsets.UTF_8);
        assertNotNull(sql);
        assertTrue(sql.contains("SELECT * FROM users"));
    }

    @Test
    void testReadSqlFromInvalidResource() {
        assertThrows(IOException.class, () -> {
            client.readSqlFromResource("non_existent_resource.sql");
        });
    }

    @Test
    void testSelectListFromFile(@TempDir Path tempDir) throws IOException, SQLException {
        String sqlContent = "SELECT * FROM users ORDER BY id";
        File tempFile = tempDir.resolve("test_select.sql").toFile();
        java.nio.file.Files.writeString(tempFile.toPath(), sqlContent, StandardCharsets.UTF_8);

        List<Map<String, Object>> users = client.selectListFromFile(tempFile.getAbsolutePath());
        assertNotNull(users);
    }

    @Test
    void testSelectOneFromFile(@TempDir Path tempDir) throws IOException, SQLException {
        client.update("INSERT INTO users (name, age, email) VALUES (?, ?, ?)",
                "FileUser", 40, "file@example.com");

        String sqlContent = "SELECT * FROM users WHERE name = ?";
        File tempFile = tempDir.resolve("test_select_one.sql").toFile();
        java.nio.file.Files.writeString(tempFile.toPath(), sqlContent, StandardCharsets.UTF_8);

        Map<String, Object> user = client.selectOneFromFile(tempFile.getAbsolutePath(), "FileUser");
        assertNotNull(user);
        assertEquals("FileUser", user.get("NAME"));
    }

    @Test
    void testSelectListFromResource() throws IOException, SQLException {
        List<Map<String, Object>> users = client.selectListFromResource("test_select_users.sql");
        assertNotNull(users);
    }

    @Test
    void testSelectOneFromResource() throws IOException, SQLException {
        client.update("INSERT INTO users (name, age, email) VALUES (?, ?, ?)",
                "ResourceUser", 45, "resource@example.com");

        Map<String, Object> user = client.selectOneFromResource("test_select_users.sql");
        assertNotNull(user);
    }

    @Test
    void testUpdateFromFile(@TempDir Path tempDir) throws IOException, SQLException {
        client.update("INSERT INTO users (name, age, email) VALUES (?, ?, ?)",
                "UpdateFromFile", 50, "old@example.com");

        String sqlContent = "UPDATE users SET age = ?, email = ? WHERE name = ?";
        File tempFile = tempDir.resolve("test_update.sql").toFile();
        java.nio.file.Files.writeString(tempFile.toPath(), sqlContent, StandardCharsets.UTF_8);

        int result = client.updateFromFile(tempFile.getAbsolutePath(),
                51, "new@example.com", "UpdateFromFile");
        assertEquals(1, result);

        Map<String, Object> user = client.selectOne("SELECT * FROM users WHERE name = ?",
                "UpdateFromFile");
        assertNotNull(user);
        assertEquals(51, user.get("AGE"));
        assertEquals("new@example.com", user.get("EMAIL"));
    }

    @Test
    void testUpdateFromResource() throws IOException, SQLException {
        client.update("INSERT INTO users (name, age, email) VALUES (?, ?, ?)",
                "UpdateFromResource", 55, "old_resource@example.com");

        int result = client.updateFromResource("test_update_user.sql",
                56, "new_resource@example.com", "UpdateFromResource");
        assertEquals(1, result);

        Map<String, Object> user = client.selectOne("SELECT * FROM users WHERE name = ?",
                "UpdateFromResource");
        assertNotNull(user);
        assertEquals(56, user.get("AGE"));
        assertEquals("new_resource@example.com", user.get("EMAIL"));
    }

    @Test
    void testWriteSqlToFileNullSql() {
        assertThrows(IllegalArgumentException.class, () -> {
            client.writeSqlToFile(null, "test.sql");
        });
    }

    @Test
    void testWriteSqlToFileEmptyPath() {
        assertThrows(IllegalArgumentException.class, () -> {
            client.writeSqlToFile("SELECT 1", "");
        });
    }

    @Test
    void testReadSqlFromFileEmptyPath() {
        assertThrows(IllegalArgumentException.class, () -> {
            client.readSqlFromFile("");
        });
    }

    @Test
    void testReadSqlFromResourceEmptyPath() {
        assertThrows(IllegalArgumentException.class, () -> {
            client.readSqlFromResource("");
        });
    }

    @Test
    void testGetActiveConnections() {
        assertTrue(client.getActiveConnections() >= 0);
    }

    @Test
    void testGetIdleConnections() {
        assertTrue(client.getIdleConnections() >= 0);
    }

    @Test
    void testIsClosed() {
        assertFalse(client.isClosed());
        client.close();
        assertTrue(client.isClosed());
    }

    @Test
    void testConstructorWithUrlUserPass() throws SQLException {
        DatabaseClient newClient = new DatabaseClient(H2_URL, H2_USER, H2_PASS);
        assertNotNull(newClient);
        assertFalse(newClient.isClosed());
        newClient.close();
    }

    @Test
    void testConstructorWithEmptyUrl() {
        assertThrows(IllegalArgumentException.class, () -> {
            new DatabaseClient("", H2_USER, H2_PASS);
        });
    }
}