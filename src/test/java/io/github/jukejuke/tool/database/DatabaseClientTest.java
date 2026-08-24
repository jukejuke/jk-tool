package io.github.jukejuke.tool.database;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
}