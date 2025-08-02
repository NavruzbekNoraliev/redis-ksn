# 🔁 Redis Key-Space Replication POC

This project implements a Redis replication layer that listens to key-space notifications (`SET`, `DEL`) and replicates them between two Redis instances (including Azure Redis). Supports both one-way and two-way replication while avoiding circular write loops.

---

## ✅ Features

- 🔔 Listens to Redis key-space events (`__keyevent@0__:*`)
- 📤 Replicates `SET` and `DEL` commands from source to target Redis
- 🔁 Supports **one-way** and **two-way** replication
- 🛡 Prevents circular replication via:
    - `key:origin` tracking (Lua script)
    - Value deduplication check
- 💡 Uses [Jedis](https://github.com/redis/jedis) for low-level Redis control
- ☁️ Compatible with regular Redis & Azure Redis (*with limitations*)

---

## 📦 Project Structure

| File | Description |
|------|-------------|
| `RedisReplicator.java` | Main logic for listening and replicating keys |
| `ReplicatorConfig.java` | Config object holding Redis connection info |
| `RedisConfig.java` | Spring configuration for Redis + keyevent setup |
| `KsnApplication.java` | Main Spring Boot application launcher |
| `RedisController.java` | (Optional) REST endpoint for testing PUT/DELETE |

---

## 🔧 Configuration

`ReplicatorConfig` should be initialized with:

```java
public String fromName;
public String toName;
public String nodeId;       // Unique identifier per node (used for circular check)
public Jedis fromJedis;     // Source Redis client
public Jedis toJedis;       // Target Redis client
public String fromHost;
public int fromPort;
