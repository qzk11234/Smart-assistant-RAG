package com.itheima.ai;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.itheima.ai.mapper")
@SpringBootApplication(exclude = MybatisPlusAutoConfiguration.class)
public class AidemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AidemoApplication.class, args);
    }

}
