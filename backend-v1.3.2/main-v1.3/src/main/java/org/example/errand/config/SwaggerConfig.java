package org.example.errand.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger 3.0 配置类（OpenAPI）
 *
 * @author ckd
 * @since 2026-03-13
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                .title("校园跑腿任务派发系统 API")
                .description("后端统一接口文档，覆盖任务发布、抢单、超时重派、任务匹配与跑手画像能力")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("ckd")));
    }
}