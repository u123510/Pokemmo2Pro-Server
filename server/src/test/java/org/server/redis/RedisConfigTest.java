package org.server.redis;

import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RedisConfigTest {
    @Test
    void redisIsDisabledUnlessExplicitlyEnabled() {
        assertFalse(RedisConfig.isEnabled(Map.of()));
        assertFalse(RedisConfig.isEnabled(Map.of("OPENMMO_REDIS_ENABLED", "false")));
    }

    @Test
    void onlineConfigurationCanEnableRedis() {
        assertTrue(RedisConfig.isEnabled(Map.of("OPENMMO_REDIS_ENABLED", "true")));
    }
}
