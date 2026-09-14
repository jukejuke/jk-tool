package io.github.jukejuke.tool.database;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DatabaseManager测试类
 * 使用H2内存数据库验证多数据源管理功能
 */
class DatabaseManagerTest {

    private static final String H2_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private static final String H2_USER = "sa";
    private static final String H2_PASS = "";

    private DatabaseManager manager;

    @BeforeEach
    void setUp() {
        manager = new DatabaseManager();
    }

    @AfterEach
    void tearDown() {
        if (manager != null) {
            manager.closeAll();
        }
    }

    @Test
    void testRegisterAndGet() throws SQLException {
        DatabaseConfig config = DatabaseConfig.builder()
                .url(H2_URL)
                .user(H2_USER)
                .pass(H2_PASS)
                .build();

        DatabaseClient client = manager.register("test", config);
        assertNotNull(client);
        assertSame(client, manager.get("test"));
    }

    @Test
    void testRegisterWithClient() throws SQLException {
        DatabaseConfig config = DatabaseConfig.builder()
                .url(H2_URL)
                .user(H2_USER)
                .pass(H2_PASS)
                .build();

        DatabaseClient client = new DatabaseClient(config);
        DatabaseClient registered = manager.register("mydb", client);
        assertNotNull(registered);
        assertSame(client, manager.get("mydb"));
    }

    @Test
    void testRegisterEmptyName() {
        DatabaseConfig config = DatabaseConfig.builder()
                .url(H2_URL)
                .user(H2_USER)
                .pass(H2_PASS)
                .build();

        assertThrows(IllegalArgumentException.class, () -> {
            manager.register("", config);
        });
    }

    @Test
    void testRegisterNullClient() {
        assertThrows(IllegalArgumentException.class, () -> {
            manager.register("test", (DatabaseClient) null);
        });
    }

    @Test
    void testRegisterNullConfig() {
        assertThrows(IllegalArgumentException.class, () -> {
            manager.register("test", (DatabaseConfig) null);
        });
    }

    @Test
    void testReplaceExisting() throws SQLException {
        DatabaseConfig config1 = DatabaseConfig.builder()
                .url(H2_URL).user(H2_USER).pass(H2_PASS).build();
        DatabaseConfig config2 = DatabaseConfig.builder()
                .url(H2_URL).user(H2_USER).pass(H2_PASS).build();

        DatabaseClient client1 = manager.register("db", config1);
        DatabaseClient client2 = manager.register("db", config2);

        assertNotSame(client1, client2);
        assertSame(client2, manager.get("db"));
    }

    @Test
    void testContains() throws SQLException {
        DatabaseConfig config = DatabaseConfig.builder()
                .url(H2_URL).user(H2_USER).pass(H2_PASS).build();

        assertFalse(manager.contains("test"));
        manager.register("test", config);
        assertTrue(manager.contains("test"));
    }

    @Test
    void testNames() throws SQLException {
        DatabaseConfig config = DatabaseConfig.builder()
                .url(H2_URL).user(H2_USER).pass(H2_PASS).build();

        Set<String> names = manager.names();
        assertTrue(names.isEmpty());

        manager.register("db1", config);
        manager.register("db2", config);

        names = manager.names();
        assertEquals(2, names.size());
        assertTrue(names.contains("db1"));
        assertTrue(names.contains("db2"));
    }

    @Test
    void testRemove() throws SQLException {
        DatabaseConfig config = DatabaseConfig.builder()
                .url(H2_URL).user(H2_USER).pass(H2_PASS).build();

        DatabaseClient client = manager.register("test", config);
        assertNotNull(manager.get("test"));

        DatabaseClient removed = manager.remove("test");
        assertSame(client, removed);
        assertNull(manager.get("test"));
        assertFalse(manager.contains("test"));
        assertTrue(removed.isClosed());
    }

    @Test
    void testRemoveNonExistent() {
        assertNull(manager.remove("nonexistent"));
    }

    @Test
    void testClose() throws SQLException {
        DatabaseConfig config = DatabaseConfig.builder()
                .url(H2_URL).user(H2_USER).pass(H2_PASS).build();

        DatabaseClient client = manager.register("test", config);
        assertFalse(client.isClosed());

        boolean result = manager.close("test");
        assertTrue(result);
        assertTrue(client.isClosed());
        assertTrue(manager.contains("test"));
    }

    @Test
    void testCloseNonExistent() {
        assertFalse(manager.close("nonexistent"));
    }

    @Test
    void testCloseAll() throws SQLException {
        DatabaseConfig config = DatabaseConfig.builder()
                .url(H2_URL).user(H2_USER).pass(H2_PASS).build();

        DatabaseClient client1 = manager.register("db1", config);
        DatabaseClient client2 = manager.register("db2", config);

        assertFalse(client1.isClosed());
        assertFalse(client2.isClosed());

        manager.closeAll();

        assertTrue(client1.isClosed());
        assertTrue(client2.isClosed());
    }

    @Test
    void testMultipleDataSourcesIsolation() throws SQLException {
        DatabaseConfig config1 = DatabaseConfig.builder()
                .url("jdbc:h2:mem:db1;DB_CLOSE_DELAY=-1").user(H2_USER).pass(H2_PASS).build();
        DatabaseConfig config2 = DatabaseConfig.builder()
                .url("jdbc:h2:mem:db2;DB_CLOSE_DELAY=-1").user(H2_USER).pass(H2_PASS).build();

        DatabaseClient client1 = manager.register("db1", config1);
        DatabaseClient client2 = manager.register("db2", config2);

        client1.update("CREATE TABLE IF NOT EXISTS mgr_test (id INT PRIMARY KEY, val VARCHAR(50))");
        client2.update("CREATE TABLE IF NOT EXISTS mgr_test (id INT PRIMARY KEY, val VARCHAR(50))");

        client1.update("INSERT INTO mgr_test (id, val) VALUES (?, ?)", 1, "db1-value");
        client2.update("INSERT INTO mgr_test (id, val) VALUES (?, ?)", 1, "db2-value");

        assertEquals("db1-value", client1.selectOne("SELECT val FROM mgr_test WHERE id = ?", 1).get("VAL"));
        assertEquals("db2-value", client2.selectOne("SELECT val FROM mgr_test WHERE id = ?", 1).get("VAL"));
    }
}
