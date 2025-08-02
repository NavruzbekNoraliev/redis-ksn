//package com.ivoyant.ksn;
//
//import jakarta.annotation.PostConstruct;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Component;
//import redis.clients.jedis.Jedis;
//import redis.clients.jedis.JedisPubSub;
//
//
//@RequiredArgsConstructor
//@Component
//public class RedisKeyEventListener {
//
//    private final Jedis sourceJedis;
//    private final Jedis targetJedis;
//    private final String redisHost;
//    private final int redisPort;
//
//    private static final String ORIGIN_MARKER_SUFFIX = ":origin";
//    private static final String THIS_NODE = "node-A";
//
//    @PostConstruct
//    public void startListening() {
//        System.out.println("✅ Redis listener starting...");
//
//        new Thread(() -> {
//            try (Jedis listenerJedis = new Jedis(redisHost, redisPort)) {
//                listenerJedis.psubscribe(new JedisPubSub() {
//                    @Override
//                    public void onPMessage(String pattern, String channel, String key) {
//                        if (key.endsWith(ORIGIN_MARKER_SUFFIX)) return;
//
//                        System.out.printf("🔔 Event: [%s], Key: [%s]%n", channel, key);
//
//                        if (channel.contains("set")) {
//                            String origin = sourceJedis.get(key + ORIGIN_MARKER_SUFFIX);
//                            if (!THIS_NODE.equals(origin)) {
//                                String value = sourceJedis.get(key);
//                                replicateToTarget(key, value);
//                            }
//                        } else if (channel.contains("del")) {
//                            deleteFromTarget(key);
//                        }
//                    }
//                }, "__keyevent@0__:set", "__keyevent@0__:del");
//            }
//        }).start();
//    }
//
//    private void replicateToTarget(String key, String value) {
//        System.out.printf("🔄 Replicating key [%s] with value [%s]%n", key, value);
//        targetJedis.set(key, value);
//        targetJedis.setex(key + ORIGIN_MARKER_SUFFIX, 5, THIS_NODE); // TTL avoids circular writes
//    }
//
//    private void deleteFromTarget(String key) {
//        System.out.printf("❌ Deleting key [%s] in target%n", key);
//        targetJedis.del(key);
//        targetJedis.del(key + ORIGIN_MARKER_SUFFIX);
//    }
//}
