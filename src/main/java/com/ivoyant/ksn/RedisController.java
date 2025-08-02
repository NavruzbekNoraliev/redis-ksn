package com.ivoyant.ksn;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import redis.clients.jedis.Jedis;

@RestController
@RequestMapping("/redis")
public class RedisController {

    private final Jedis sourceJedis;

    @Autowired
    public RedisController(@Qualifier("jedis6379") Jedis sourceJedis) {
        this.sourceJedis = sourceJedis;
    }

    @PostMapping("/set")
    public String setKey(@RequestParam String key, @RequestParam String value) {
        sourceJedis.set(key, value);
        return "✅ Key [" + key + "] set to [" + value + "]";
    }

    @DeleteMapping("/delete")
    public String deleteKey(@RequestParam String key) {
        sourceJedis.del(key);
        return "🗑️ Key [" + key + "] deleted";
    }
}
