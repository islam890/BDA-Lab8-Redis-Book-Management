package com.bda;

import redis.clients.jedis.Jedis;

public class RedisConfig {

    private static final String REDIS_HOST = "localhost";
    private static final int REDIS_PORT = 6379;

    public static Jedis getConnection() {
        return new Jedis(REDIS_HOST, REDIS_PORT);
    }

    public static void testConnection() {
        try (Jedis jedis = getConnection()) {
            String response = jedis.ping();
            System.out.println("Redis Connection: " + response);
        } catch (Exception e) {
            System.err.println("Redis Connection Failed: " + e.getMessage());
        }
    }
}
