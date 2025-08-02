package com.ivoyant.ksn;

import redis.clients.jedis.Jedis;

public class ReplicatorConfig {
    public final String nodeId;
    public final Jedis fromJedis; // for bean naming
    public final Jedis toJedis;
    public final String fromName;
    public final String toName;

    public final String fromHost;
    public final int fromPort;

    public ReplicatorConfig(String nodeId, Jedis fromJedis, Jedis toJedis, String fromName, String toName, String fromHost, int fromPort) {
        this.nodeId = nodeId;
        this.fromJedis = fromJedis;
        this.toJedis = toJedis;
        this.fromName = fromName;
        this.toName = toName;
        this.fromHost = fromHost;
        this.fromPort = fromPort;
    }
}
