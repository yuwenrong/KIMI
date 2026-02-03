package com.example.kimi.service;

import com.example.kimi.entity.User;
import com.example.kimi.repository.UserRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class UserService {
    
    private final UserRepository userRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    
    private static final String USER_CACHE_KEY = "user:";
    private static final long CACHE_TTL = 60; // 60分钟
    
    public UserService(UserRepository userRepository, 
                      RedisTemplate<String, Object> redisTemplate) {
        this.userRepository = userRepository;
        this.redisTemplate = redisTemplate;
    }
    
    /**
     * 创建用户
     */
    public User createUser(String username, String nickname, String userType) {
        User user = new User();
        user.setUsername(username);
        user.setNickname(nickname);
        user.setUserType(userType);
        return userRepository.save(user);
    }
    
    /**
     * 获取用户
     */
    public User getUser(Long id) {
        // 尝试从缓存获取
        String cacheKey = USER_CACHE_KEY + id;
        User cached = (User) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }
        
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 存入缓存
        redisTemplate.opsForValue().set(cacheKey, user, CACHE_TTL, TimeUnit.MINUTES);
        
        return user;
    }
    
    /**
     * 获取所有用户
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * 初始化测试用户
     */
    public void initTestUsers() {
        if (userRepository.count() == 0) {
            createUser("user001", "张三", "NORMAL");
            createUser("user002", "李四", "VIP");
            createUser("user003", "王五", "SVIP");
            createUser("user004", "赵六", "NORMAL");
            createUser("user005", "钱七", "VIP");
        }
    }
}
