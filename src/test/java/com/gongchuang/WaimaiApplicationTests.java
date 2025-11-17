package com.gongchuang;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.DataType;
import org.springframework.data.redis.core.*;
import redis.clients.jedis.Jedis;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@SpringBootTest
class WaimaiApplicationTests {

    @Autowired
    private RedisTemplate redisTemplate;

    @Test
    void contextLoads() {
        System.out.println("hello");
    }


    /**
     * Jedis客户端，java操作redis
     */
    @Test
    void testJedis(){
        // 1.建立连接（连接远程redis服务）
        // ip 端口
        Jedis jedis = new Jedis("47.105.104.196", 6379);
        // 密码
        jedis.auth("123456");
        // 2.操作redis
        jedis.set("hello", "world");
        String hello = jedis.get("hello");
        System.out.println(hello);
        jedis.del("hello");


        Set<String> keys = jedis.keys("*");
        for (String key : keys) {
            System.out.println(key);
        }
        // 3.关闭连接
        jedis.close();
    }

    /**
     *  spring data redis 操作 String
     */
    @Test
    public void testSpringDataRedisWithString(){
        // string 操作----------

        // 普通set get
        redisTemplate.opsForValue().set("daohe", "共创");
        String val = (String) redisTemplate.opsForValue().get("daohe");
        System.out.println(val);

        // 设置超时的
        redisTemplate.opsForValue().set("timeOutKey", "10秒",10L, TimeUnit.SECONDS);

        // 设置不可覆盖key的
        redisTemplate.opsForValue().setIfAbsent("daohe","啊啊哈");
    }

    /**
     *  spring data redis 操作 Hash
     */
    @Test
    public void testSpringDataRedisWithHash(){

        HashOperations hashOperations = redisTemplate.opsForHash();

        // 存
        hashOperations.put("hash1","name","张三");
        hashOperations.put("hash1","age","10");
        hashOperations.put("hash1","address","qd");

        // 取
        String name = (String) hashOperations.get("hash1", "name");
        String age = (String) hashOperations.get("hash1", "age");
        String address = (String) hashOperations.get("hash1", "address");
        System.out.println("name:"+name);
        System.out.println("age:"+age);
        System.out.println("address:"+address);

        // 获取hash结构中所有的字段(Set)
        Set hash1 = hashOperations.keys("hash1");
        for (Object o : hash1) {
            System.out.println(o);
        }

        // 获取hash结构总所有的值
        List hash2 = hashOperations.values("hash1");
        for (Object o : hash2) {
            System.out.println(o);
        }
    }


    /**
     *  spring data redis 操作 List
     */
    @Test
    public void testSpringDataRedisWithList(){
        // 获取对象
        ListOperations listOperations = redisTemplate.opsForList();

        // 存
        listOperations.leftPushAll("javaList","a","b","c","d");

        // 取
        List<String> javaList = listOperations.range("javaList", 0, -1);
        for (String value : javaList) {
            System.out.println(value);
        }

        // 获取个数
        Long javaList1 = listOperations.size("javaList");
        System.out.println(javaList1);
        int i = javaList1.intValue();
        // 删
        for (int j = 0; j < i; j++) {
            String popValue = (String) listOperations.rightPop("javaList");
            System.out.println(popValue);
        }

    }

    /**
     *  spring data redis 操作 Set
     */
    @Test
    public void testSpringDataRedisWithSet(){

        // 获取对应对象
        SetOperations setOperations = redisTemplate.opsForSet();

        // 存
        setOperations.add("javaSet","set2","set3");

        // 取
        Set<String> javaSet = setOperations.members("javaSet");
        for (String value : javaSet) {
            System.out.println(value);
        }

        // 删
        javaSet.remove("set3");


    }

    /**
     *  spring data redis 操作 ZSet
     */
    @Test
    public void testSpringDataRedisWithZSet(){
        // 有序，不重复，根据score来判断
        // 获取对象
        ZSetOperations zSetOperations = redisTemplate.opsForZSet();

        // 增
        zSetOperations.add("javaZSet",'a',10.0);
        zSetOperations.add("javaZSet",'b',11.0);
        zSetOperations.add("javaZSet",'c',12.0);
        zSetOperations.add("javaZSet",'a',13.0);

        // 查
        Set javaZSet = zSetOperations.range("javaZSet", 0, -1);
        for (Object value : javaZSet) {
            System.out.println(value);
        }

        // 改
        zSetOperations.incrementScore("javaZSet",'c',10.0);
        // 删
        zSetOperations.remove("javaZSet",'b');

        // 查
        javaZSet = zSetOperations.range("javaZSet", 0, -1);
        for (Object value : javaZSet) {
            System.out.println(value);
        }
    }

    /**
     *  spring data redis 操作 通用
     */
    @Test
    public void testSpringDataRedisWithCommon(){

        // 获取所有的key
        Set keys = redisTemplate.keys("*");
        for (Object key : keys) {
            System.out.println(key);
        }

        // 某个key是否存在
        Boolean hello = redisTemplate.hasKey("hello");
        System.out.println("hello存在么？：" + hello);

        // 某个key的类型
        DataType hello1 = redisTemplate.type("hello");
        System.out.println("hello的类型是：" + hello1.name());

        // 删除某个key
        Boolean delete = redisTemplate.delete("hello");
        System.out.println("hello删除结果：" + delete);


    }

}
