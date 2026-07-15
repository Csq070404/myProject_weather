package org.csc.myproject_weather.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class RedisConfig {
    public RedisCacheManager cacheManager(RedisConnectionFactory factory){
        RedisCacheConfiguration defaultConfig=RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30));
        Map<String,RedisCacheConfiguration> map=new HashMap<>();
        map.put("weather",defaultConfig.entryTtl(Duration.ofMinutes(10)));
        return RedisCacheManager.builder(factory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(map)
                .build();
    }
}