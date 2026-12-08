package com.xinxiang.market.web.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI hometownMarketOpenApi() {
        String schemeName = "BearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("家乡特色产品交易平台 API")
                        .description("Spring Boot + MyBatis-Plus + MySQL 课程设计接口文档。\n\n"
                                + "【使用顺序】1. 调用 POST /api/auth/captcha 获取图形验证码；"
                                + "2. 调用 POST /api/auth/login 登录，复制返回数据里的 token；"
                                + "3. 点击右上角 Authorize，把 token 粘进去；"
                                + "4. 再调用需要登录的接口。\n\n"
                                + "【演示账号】密码均为 123456：customer01（买家）、seller01（商家）、admin01（管理员）。\n\n"
                                + "【公开接口】商品列表、商品详情、商品评价、分类查询、验证码、登录、注册和健康检查不需要 token。")
                        .version("1.0.0"))
                .servers(Collections.singletonList(
                        new Server().url("/").description("当前访问地址（本机或公网均可）")))
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(new Components().addSecuritySchemes(schemeName,
                        new SecurityScheme()
                                .name(schemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
