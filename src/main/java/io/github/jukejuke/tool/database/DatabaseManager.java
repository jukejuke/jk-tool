package io.github.jukejuke.tool.database;

import io.github.jukejuke.tool.string.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 多数据源管理器（实例化，非static）
 * 支持按名称注册、获取、移除和关闭多个 {@link DatabaseClient} 实例，
 * 用于同时管理多个不同的数据库连接。
 */
@Slf4j
public class DatabaseManager {

    /**
     * 数据源注册表，名称 -> 数据库客户端
     */
    private final Map<String, DatabaseClient> clients = new LinkedHashMap<>();

    /**
     * 注册数据库客户端
     * @param name 数据源名称
     * @param client 数据库客户端
     * @return 注册的客户端
     */
    public DatabaseClient register(String name, DatabaseClient client) {
        if (StringUtils.isEmpty(name)) {
            throw new IllegalArgumentException("数据源名称不能为空");
        }
        if (client == null) {
            throw new IllegalArgumentException("数据库客户端不能为空");
        }
        DatabaseClient old = clients.put(name, client);
        if (old != null && old != client) {
            log.info("数据源 {} 已存在，已替换为新客户端", name);
        }
        log.info("注册数据源成功: {}", name);
        return client;
    }

    /**
     * 根据配置注册数据库客户端
     * @param name 数据源名称
     * @param config 数据库配置
     * @return 注册的客户端
     */
    public DatabaseClient register(String name, DatabaseConfig config) {
        return register(name, new DatabaseClient(config));
    }

    /**
     * 按名称获取数据库客户端
     * @param name 数据源名称
     * @return 数据库客户端，不存在则返回null
     */
    public DatabaseClient get(String name) {
        return clients.get(name);
    }

    /**
     * 按名称移除数据库客户端，并关闭其连接池
     * @param name 数据源名称
     * @return 被移除的客户端，不存在则返回null
     */
    public DatabaseClient remove(String name) {
        DatabaseClient removed = clients.remove(name);
        if (removed != null) {
            removed.close();
            log.info("移除数据源成功: {}", name);
        }
        return removed;
    }

    /**
     * 判断是否已注册指定名称的数据源
     * @param name 数据源名称
     * @return 是否存在
     */
    public boolean contains(String name) {
        return clients.containsKey(name);
    }

    /**
     * 获取所有已注册的数据源名称
     * @return 数据源名称集合
     */
    public Set<String> names() {
        return Collections.unmodifiableSet(clients.keySet());
    }

    /**
     * 关闭指定名称的数据源连接池（保留注册关系）
     * @param name 数据源名称
     * @return 是否关闭成功
     */
    public boolean close(String name) {
        DatabaseClient client = clients.get(name);
        if (client == null) {
            return false;
        }
        client.close();
        return true;
    }

    /**
     * 关闭所有已注册的数据源连接池
     */
    public void closeAll() {
        int count = 0;
        for (DatabaseClient client : clients.values()) {
            client.close();
            count++;
        }
        log.info("已关闭 {} 个数据源", count);
    }
}