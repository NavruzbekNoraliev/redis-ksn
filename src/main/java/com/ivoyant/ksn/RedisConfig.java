package com.ivoyant.ksn;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.Jedis;

@Configuration
public class RedisConfig {

    @Value("${redis.host}")
    private String redisHost;

    @Value("${redis.port}")
    private int redisPort;

    @Value("${replica.redis.host}")
    private String replicaRedisHost;

    @Value("${replica.redis.port}")
    private int replicaRedisPort;

    @Bean(name = "jedis6379")
    public Jedis jedis6379() {
        return new Jedis(redisHost, redisPort);
    }

    @Bean(name = "jedis6380")
    public Jedis jedis6380() {
        return new Jedis(replicaRedisHost, replicaRedisPort);
    }

    @Bean
    public ReplicatorConfig replicatorAtoB(@Qualifier("jedis6379") Jedis jedisA,
                                           @Qualifier("jedis6380") Jedis jedisB) {
        return new ReplicatorConfig("node-A", jedisA, jedisB, "Redis-6379", "Redis-6380", "localhost", 6379);
    }

    @Bean
    public ReplicatorConfig replicatorBtoA(@Qualifier("jedis6380") Jedis jedisB,
                                           @Qualifier("jedis6379") Jedis jedisA) {
        return new ReplicatorConfig("node-B", jedisB, jedisA, "Redis-6380", "Redis-6379", "localhost", 6380);
    }
}
