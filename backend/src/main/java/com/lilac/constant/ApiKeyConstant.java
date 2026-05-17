package com.lilac.constant;

import java.security.SecureRandom;
import java.util.Base64;

public interface ApiKeyConstant {

    /**
     * 随机数生成器
     */
    SecureRandom RANDOM = new SecureRandom();
    /**
     * Base64 编码器
     */
    Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    /**
     * accessKey 前缀
     */
    String ACCESS_KEY_PREFIX = "AK";
    /**
     * accessKey 长度
     */
    Integer ACCESS_KEY_BYTES = 18;
    /**
     * secretKey 长度
     */
    Integer SECRET_KEY_BYTES = 36;
}
