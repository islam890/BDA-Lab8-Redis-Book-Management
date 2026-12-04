package com.bda;

import redis.clients.jedis.Jedis;

public class RedisConfig {

    private static final String REDIS_HOST = "localhost";
    private static final int REDIS_PORT = 6379;

    // Default database is DB1.
    // Maven tests can override this using -Dredis.database=2.
    private static final int REDIS_DATABASE =
            Integer.getInteger("redis.database", 1);

    public static Jedis getConnection() {
        return getConnection(REDIS_DATABASE);
    }

    public static Jedis getConnection(int database) {
        Jedis jedis = new Jedis(REDIS_HOST, REDIS_PORT);
        jedis.select(database);
        return jedis;
    }

    public static void testConnection() {
        try (Jedis jedis = getConnection()) {

            String response = jedis.ping();

            System.out.println("Redis Connection: " + response);
            System.out.println("Redis Database: " + REDIS_DATABASE);

        } catch (Exception e) {
            System.err.println(
                    "Redis Connection Failed: " + e.getMessage()
            );
        }
    }
}
