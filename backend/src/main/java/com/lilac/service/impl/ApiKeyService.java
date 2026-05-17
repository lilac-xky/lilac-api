package com.lilac.service.impl;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lilac.domain.entity.ApiKey;
import com.lilac.domain.vo.ApiKeyVO;

import java.util.List;

/**
 * 开放接口密钥服务
 */
public interface ApiKeyService extends IService<ApiKey> {

    /**
     * 为指定用户生成一对新的 accessKey/secretKey
     *
     * @param userId 用户 id
     * @return 含明文 secretKey 的 VO，仅此次可见
     */
    ApiKeyVO generate(Long userId);

    /**
     * 查询某用户的全部密钥
     *
     * @param userId 用户 id
     * @return 密钥列表，secretKey 已脱敏
     */
    List<ApiKeyVO> listByUser(Long userId);

    /**
     * 软删除指定密钥
     *
     * @param id     密钥 id
     * @param userId 当前用户 id，仅本人可删
     * @return 删除结果
     */
    boolean deleteByOwner(Long id, Long userId);

    /**
     * 根据 accessKey 查询启用中的密钥，用于签名校验
     *
     * @param accessKey 公钥
     * @return 启用中的密钥；若不存在或已禁用则返回 null
     */
    ApiKey getEnabledByAccessKey(String accessKey);
}
