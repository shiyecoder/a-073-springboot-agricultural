package com.farm.product;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 农产品管理系统 - 启动类
 * <p>
 * 基于SpringBoot + MyBatis + Vue的农产品管理系统后端服务
 * </p>
 *
 * @MapperScan 自动扫描Mapper接口所在的包，无需在每个Mapper上加@Mapper注解
 */
@SpringBootApplication
@MapperScan("com.farm.product.mapper")
public class FarmProductApplication {

    public static void main(String[] args) {
        SpringApplication.run(FarmProductApplication.class, args);
        System.out.println("==================================");
        System.out.println("  农产品管理系统后端启动成功！");
        System.out.println("  访问地址: http://localhost:8085");
        System.out.println("==================================");
    }

}
