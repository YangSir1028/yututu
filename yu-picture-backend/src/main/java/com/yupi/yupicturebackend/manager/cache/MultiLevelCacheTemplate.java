package com.yupi.yupicturebackend.manager.cache;


import com.github.benmanes.caffeine.cache.Cache;
import org.springframework.data.redis.core.StringRedisTemplate;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;


public abstract class MultiLevelCacheTemplate<T> {


    @Resource
    private Cache<String, String> localCache;


    @Resource
    private StringRedisTemplate stringRedisTemplate;



    /**
     * 模板方法
     */
    public T execute(String cacheKey) {


        // 1. 查询本地缓存
        String cacheValue =
                localCache.getIfPresent(cacheKey);


        if (cacheValue != null) {

            return deserialize(cacheValue);
        }



        // 2. 查询 Redis
        cacheValue =
                stringRedisTemplate.opsForValue()
                        .get(cacheKey);


        if (cacheValue != null) {


            // Redis命中，回填本地缓存
            localCache.put(
                    cacheKey,
                    cacheValue
            );


            return deserialize(cacheValue);
        }



        // 3. 查询数据库
        T data = queryData();



        // 4. 写缓存

        cacheValue =
                serialize(data);


        // 写Caffeine
        localCache.put(
                cacheKey,
                cacheValue
        );


        // 写Redis
        stringRedisTemplate.opsForValue()
                .set(
                        cacheKey,
                        cacheValue,
                        5,
                        TimeUnit.MINUTES
                );


        return data;
    }



    /**
     * 子类实现数据库查询
     */
    protected abstract T queryData();



    /**
     * 序列化
     */
    protected abstract String serialize(T data);



    /**
     * 反序列化
     */
    protected abstract T deserialize(String value);

}