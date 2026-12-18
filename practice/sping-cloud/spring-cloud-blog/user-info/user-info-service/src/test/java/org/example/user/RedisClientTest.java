package org.example.user;

import org.example.common.utils.Redis;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class RedisClientTest {
    @Autowired
    private Redis redis;
    @Test
    void test() {
        System.out.println(redis.set("aa", "cc"));
    }
}
