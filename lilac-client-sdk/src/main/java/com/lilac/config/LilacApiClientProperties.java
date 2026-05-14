package com.lilac.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 配置类
 */
@Data
@ConfigurationProperties(prefix = "lilac.client")
public class LilacApiClientProperties {

    /**
     * 访问密钥
     */
    private String accessKey;

    /**
     * 私钥
     */
    private String secretKey;

    /**
     * 服务端地址
     */
    private String endpoint = "https://api.lilac.com";

    /**
     * 连接超时时间（毫秒），默认 5000
     */
    private int connectTimeout = 5000;

    /**
     * 读取超时时间（毫秒），默认 10000
     */
    private int readTimeout = 10000;
}