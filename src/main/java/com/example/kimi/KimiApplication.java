package com.example.kimi;

import com.example.kimi.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class KimiApplication {

	public static void main(String[] args) {
		SpringApplication.run(KimiApplication.class, args);
	}

	/**
	 * 应用启动时初始化测试数据
	 */
	@Bean
	CommandLineRunner init(UserService userService) {
		return args -> {
			// 初始化测试用户
			userService.initTestUsers();
			System.out.println("========================================");
			System.out.println("🎁 营销活动平台已启动！");
			System.out.println("📱 访问地址: http://localhost:8080");
			System.out.println("========================================");
		};
	}
}
