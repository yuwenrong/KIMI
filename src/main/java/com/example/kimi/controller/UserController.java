package com.example.kimi.controller;

import com.example.kimi.dto.ApiResponse;
import com.example.kimi.entity.User;
import com.example.kimi.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    /**
     * 获取所有用户
     */
    @GetMapping
    public ApiResponse<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ApiResponse.success(users);
    }
    
    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public ApiResponse<User> getUser(@PathVariable Long id) {
        User user = userService.getUser(id);
        return ApiResponse.success(user);
    }
    
    /**
     * 创建用户
     */
    @PostMapping
    public ApiResponse<User> createUser(@RequestParam String username,
                                        @RequestParam String nickname,
                                        @RequestParam(required = false, defaultValue = "NORMAL") String userType) {
        User user = userService.createUser(username, nickname, userType);
        return ApiResponse.success("用户创建成功", user);
    }
    
    /**
     * 初始化测试用户
     */
    @PostMapping("/init")
    public ApiResponse<Void> initUsers() {
        userService.initTestUsers();
        return ApiResponse.success("测试用户初始化完成", null);
    }
}
