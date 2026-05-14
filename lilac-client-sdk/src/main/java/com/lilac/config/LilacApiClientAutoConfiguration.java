package com.lilac.config;

import com.lilac.client.LilacApiClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 自动配置
 */
@Configuration
@EnableConfigurationProperties(LilacApiClientProperties.class)
@ConditionalOnProperty(prefix = "lilac.client", name = "access-key")
public class LilacApiClientAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean  // 如果用户自己定义了 LilacClient Bean，则不自动创建
    public LilacApiClient lilacApiClient(LilacApiClientProperties properties) {
        return new LilacApiClient(
                properties.getAccessKey(),
                properties.getSecretKey(),
                properties.getEndpoint(),
                properties.getConnectTimeout(),
                properties.getReadTimeout()
        );
    }
}