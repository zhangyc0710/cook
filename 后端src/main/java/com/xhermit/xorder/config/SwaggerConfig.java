package com.xhermit.xorder.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 适配Spring Boot 3.x的Swagger/OpenAPI配置
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI createRestApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("点餐系统API文档")
                        .description("点餐系统-用户/菜品/购物车/订单/评论模块接口")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("xhermit")
                                .email("xhermit@example.com")));
    }
}