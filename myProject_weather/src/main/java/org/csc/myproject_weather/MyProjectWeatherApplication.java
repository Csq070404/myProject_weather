package org.csc.myproject_weather;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication(scanBasePackages = "org.csc.myproject_weather")
@MapperScan("org.csc.myproject_weather.mapper")
@EnableCaching
public class MyProjectWeatherApplication {
    public static void main(String[] args) {
        SpringApplication.run(MyProjectWeatherApplication.class, args);
    }
    // 删掉这里的RestTemplate Bean定义！WebConfig已经提供了
}