package com.jsh.erp.service;

import com.jsh.erp.constants.BusinessConstants;
import com.jsh.erp.utils.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.DataType;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Description
 *
 * @author jisheng hua
 * @Date: 2021/1/28 18:10
 */
@Component
public class RedisService {

    @Resource
    public RedisTemplate redisTemplate;

    public static final String ACCESS_TOKEN = "X-Access-Token";

    private final ConcurrentHashMap<String, ConcurrentHashMap<String, String>> sessionMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, String> valueMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> valueTTL = new ConcurrentHashMap<>();

    @Autowired(required = false)
    public void setRedisTemplate(RedisTemplate redisTemplate) {
        RedisSerializer stringSerializer = new StringRedisSerializer();
        redisTemplate.setKeySerializer(stringSerializer);
        redisTemplate.setValueSerializer(stringSerializer);
        redisTemplate.setHashKeySerializer(stringSerializer);
        redisTemplate.setHashValueSerializer(stringSerializer);
        this.redisTemplate = redisTemplate;
    }

    /**
     * @author jisheng hua
     * description:
     *  从session中获取信息
     *@date: 2021/1/28 18:10
     * @Param: request
     * @Param: key
     * @return Object
     */
    public Object getObjectFromSessionByKey(HttpServletRequest request, String key){
        Object obj=null;
        if(request==null){
            return null;
        }
        String token = request.getHeader(ACCESS_TOKEN);
        if(token!=null) {
            try {
                if(redisTemplate.opsForHash().hasKey(token,key)){
                    obj=redisTemplate.opsForHash().get(token,key);
                    redisTemplate.expire(token, BusinessConstants.MAX_SESSION_IN_SECONDS, TimeUnit.SECONDS);
                }
            } catch (Exception e) {
                Map<String,String> m = sessionMap.get(token);
                if(m!=null){
                    String v = m.get(key);
                    if(v!=null){
                        obj = v;
                    }
                }
            }
        }
        return obj;
    }

    /**
     * 获得缓存的基本对象。
     *
     * @param key 缓存键值
     * @return 缓存键值对应的数据
     */
    public <T> T getCacheObject(final String key)
    {
        try {
            ValueOperations<String, T> operation = redisTemplate.opsForValue();
            return operation.get(key);
        } catch (Exception e) {
            Long ttl = valueTTL.get(key);
            if(ttl!=null && ttl < System.currentTimeMillis()){
                valueMap.remove(key);
                valueTTL.remove(key);
                return null;
            }
            return (T) valueMap.get(key);
        }
    }

    /**
     * @author jisheng hua
     * description:
     *  将信息放入session或者redis中
     *@date: 2021/1/28 18:10
     * @Param: request
     * @Param: key
     * @Param: obj
     * @return
     */
    public void storageObjectBySession(String token, String key, Object obj) {
        try {
            redisTemplate.opsForHash().put(token, key, obj.toString());
            redisTemplate.expire(token, BusinessConstants.MAX_SESSION_IN_SECONDS, TimeUnit.SECONDS);
        } catch (Exception e) {
            sessionMap.computeIfAbsent(token, k -> new ConcurrentHashMap<>()).put(key, obj.toString());
        }
    }

    /**
     * @author jisheng hua
     *  description:
     *  将信息放入session或者redis中
     * @date: 2024/5/28 20:10
     * @return
     */
    public void storageCaptchaObject(String verifyKey, String codeNum) {
        try {
            redisTemplate.opsForValue().set(verifyKey, codeNum, BusinessConstants.CAPTCHA_EXPIRATION, TimeUnit.MINUTES);
        } catch (Exception e) {
            valueMap.put(verifyKey, codeNum);
            long ttlMs = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(BusinessConstants.CAPTCHA_EXPIRATION);
            valueTTL.put(verifyKey, ttlMs);
        }
    }

    /**
     * 带有效时间缓存数据
     * @param key
     * @param value
     * @param time 单位秒
     */
    public void storageKeyWithTime(String key, String value, Long time) {
        try {
            redisTemplate.opsForValue().set(key, value, time, TimeUnit.SECONDS);
        } catch (Exception e) {
            valueMap.put(key, value);
            long ttlMs = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(time);
            valueTTL.put(key, ttlMs);
        }
    }

    /**
     * 删除单个对象
     *
     * @param key
     */
    public boolean deleteObject(final String key)
    {
        try {
            return redisTemplate.delete(key);
        } catch (Exception e) {
            valueTTL.remove(key);
            return valueMap.remove(key) != null;
        }
    }

    /**
     * @author jisheng hua
     * description:
     *  将信息从session或者redis中移除
     *@date: 2021/1/28 18:10
     * @Param: request
     * @Param: key
     * @Param: obj
     * @return
     */
    public void deleteObjectBySession(HttpServletRequest request, String key){
        if(request!=null){
            String token = request.getHeader(ACCESS_TOKEN);
            if(StringUtil.isNotEmpty(token)){
                try {
                    redisTemplate.opsForHash().delete(token, key);
                } catch (Exception e) {
                    Map<String,String> m = sessionMap.get(token);
                    if(m!=null){
                        m.remove(key);
                    }
                }
            }
        }
    }

    /**
     * @author jisheng hua
     * 将信息从redis中移除，比对user和ip
     * @param userId
     * @param clientIp
     */
    public void deleteObjectByUserAndIp(Long userId, String clientIp){
        try {
            Set<String> tokens = redisTemplate.keys("*");
            for(String token : tokens) {
                if (redisTemplate.hasKey(token) && redisTemplate.type(token) == DataType.HASH) {
                    Object userIdValue = redisTemplate.opsForHash().get(token, "userId");
                    Object clientIpValue = redisTemplate.opsForHash().get(token, "clientIp");
                    if(userIdValue!=null && clientIpValue!=null && userIdValue.equals(userId.toString()) && clientIpValue.equals(clientIp)) {
                        redisTemplate.opsForHash().delete(token, "userId");
                    }
                }
            }
        } catch (Exception e) {
            for(Map.Entry<String, ConcurrentHashMap<String,String>> entry : sessionMap.entrySet()){
                String token = entry.getKey();
                ConcurrentHashMap<String,String> m = entry.getValue();
                String uid = m.get("userId");
                String cip = m.get("clientIp");
                if(uid!=null && cip!=null && uid.equals(userId.toString()) && cip.equals(clientIp)){
                    m.remove("userId");
                }
            }
        }
    }

    /**
     * @author jisheng hua
     * 将信息从redis中移除，比对user
     * @param userId
     */
    public void deleteObjectByUser(Long userId){
        try {
            Set<String> tokens = redisTemplate.keys("*");
            for(String token : tokens) {
                if (redisTemplate.hasKey(token) && redisTemplate.type(token) == DataType.HASH) {
                    Object userIdValue = redisTemplate.opsForHash().get(token, "userId");
                    if(userIdValue!=null && userIdValue.equals(userId.toString())) {
                        redisTemplate.opsForHash().delete(token, "userId");
                    }
                }
            }
        } catch (Exception e) {
            for(Map.Entry<String, ConcurrentHashMap<String,String>> entry : sessionMap.entrySet()){
                ConcurrentHashMap<String,String> m = entry.getValue();
                String uid = m.get("userId");
                if(uid!=null && uid.equals(userId.toString())){
                    m.remove("userId");
                }
            }
        }
    }
}
