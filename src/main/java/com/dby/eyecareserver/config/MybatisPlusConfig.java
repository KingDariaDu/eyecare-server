package com.dby.eyecareserver.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置。
 * <p>
 * 关键点：必须注册分页插件，否则 {@code page()} 不会追加 LIMIT，
 * 会把全表查进内存（一期就是这个问题，分页参数实际无效）。
 * </p>
 */
@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.MYSQL);
        pagination.setMaxLimit(100L);   // 单页最多 100 条，防止恶意大页
        pagination.setOverflow(false);  // 页码越界返回空列表而不是首页
        interceptor.addInnerInterceptor(pagination);
        return interceptor;
    }
}
