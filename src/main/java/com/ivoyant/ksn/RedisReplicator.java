package com.ivoyant.ksn;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RedisReplicator {

    private final List<ReplicatorConfig> configs;

    @PostConstruct
    public void startAllReplicators() {
        for (ReplicatorConfig config : configs) {
            startReplicator(config);
        }
    }

    public void startReplicator(ReplicatorConfig config) {
        new Thread(() -> {
            System.out.printf("🚀 Starting replicator: %s → %s%n", config.fromName, config.toName);

            // Use dedicated Jedis for subscribing
            try (Jedis listener = new Jedis(config.fromHost, config.fromPort)) {
                listener.psubscribe(new JedisPubSub() {
                    @Override
                    public void onPMessage(String pattern, String channel, String key) {
                        if (key.endsWith(":origin")) return;

                        System.out.printf("🔔 %s: Event [%s] Key [%s]%n", config.fromName, channel, key);

                        // Use a separate connection for GET/SET/DEL
                        try (Jedis readJedis = new Jedis(config.fromHost, config.fromPort)) {
                            if (channel.contains("set")) {
                                String origin = readJedis.get(key + ":origin");
                                if (!config.nodeId.equals(origin)) {
                                    String value = readJedis.get(key);
                                    replicateToTarget(config, key, value);
                                }
                            } else if (channel.contains("del")) {
                                deleteFromTarget(config, key);
                            }
                        }
                    }
                }, "__keyevent@0__:set", "__keyevent@0__:del");
            }
        }).start();
    }

    private void replicateToTarget(ReplicatorConfig config, String key, String value) {
        Jedis readTarget = config.toJedis;

        // 🔁 Avoid unnecessary writes that cause loops
        String currentValue = readTarget.get(key);
        if (value != null && value.equals(currentValue)) {
            return; // Skip writing same value
        }

        System.out.printf("🔄 Replicating %s → %s: %s = %s%n", config.fromName, config.toName, key, value);

        String luaScript = """
        local currentOrigin = redis.call('GET', KEYS[2])
        if currentOrigin == ARGV[3] then
            return 0 -- Skip if the origin is the same as the current node
        end
        redis.call('SET', KEYS[1], ARGV[1])
        redis.call('SETEX', KEYS[2], tonumber(ARGV[2]), ARGV[3])
        return 1
    """;

        readTarget.eval(luaScript,
                List.of(key, key + ":origin"),
                List.of(value, "5", config.nodeId));
    }



    private void deleteFromTarget(ReplicatorConfig config, String key) {
        System.out.printf("❌ Deleting %s from %s%n", key, config.toName);
        config.toJedis.del(key);
        config.toJedis.del(key + ":origin");
    }
}
