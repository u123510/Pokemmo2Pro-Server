package org.server.redis;

import com.google.gson.Gson;
import redis.clients.jedis.Jedis;

public class RedisUtil {
    private static final Gson gson = new Gson();
    public static final String CHAT_QUEUE_KEY = "chat:queue";

    public static void pushToQueue(Object message) {
        if (!RedisConfig.isEnabled()) return;
        try (Jedis jedis = RedisConfig.getJedisPool().getResource()) {
            String jsonMessage = gson.toJson(message);
            jedis.lpush(CHAT_QUEUE_KEY, jsonMessage);
        }
    }

    public static String popFromQueue() {
        if (!RedisConfig.isEnabled()) return null;
        try (Jedis jedis = RedisConfig.getJedisPool().getResource()) {
            return jedis.rpop(CHAT_QUEUE_KEY);
        }
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        return gson.fromJson(json, clazz);
    }
}
