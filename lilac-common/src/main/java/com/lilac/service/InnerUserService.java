package com.lilac.service;

import com.lilac.domain.entity.ApiKey;

/**
 * 内部用户服务
 *
 * @author lilac
 */
public interface InnerUserService {

    /**
     * 根据accessKey查询用户
     *
     * @param accessKey accessKey
     * @return ApiKey
     */
    ApiKey getInvokeUser(String accessKey);

}