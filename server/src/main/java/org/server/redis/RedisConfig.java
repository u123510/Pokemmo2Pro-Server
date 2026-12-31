package org.server.redis;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

public class RedisConfig {
    private static final Logger log = LoggerFactory.getLogger(RedisConfig.class);
    private static final boolean enabled = isEnabled(System.getenv());
    private static final JedisPool jedisPool = enabled ? createPool() : null;

    static {
        if (!enabled) {
            log.info("Redis disabled; cross-server chat broadcasting is unavailable");
        }
    }

    static boolean isEnabled(Map<String, String> environment) {
        return Boolean.parseBoolean(environment.getOrDefault("OPENMMO_REDIS_ENABLED", "false"));
    }

    public static boolean isEnabled() {
        return enabled;
    }

    private static JedisPool createPool() {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(1000);
        poolConfig.setMaxIdle(10);
        poolConfig.setMinIdle(5);
        poolConfig.setTestOnBorrow(true);
        return new JedisPool(poolConfig, "localhost", 6379, 3000);
    }

    public static JedisPool getJedisPool() {
        if (!enabled) {
            throw new IllegalStateException("Redis is disabled; set OPENMMO_REDIS_ENABLED=true to enable it");
        }
        return jedisPool;
    }

    public static void close() {
        if (jedisPool != null) jedisPool.close();
    }
}
