package com.lilac.service.impl.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lilac.domain.entity.ApiKey;
import com.lilac.domain.vo.ApiKeyVO;
import com.lilac.enums.HttpsCodeEnum;
import com.lilac.exception.BusinessException;
import com.lilac.mapper.ApiKeyMapper;
import com.lilac.service.impl.ApiKeyService;
import com.lilac.service.impl.UserInterfaceInfoService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static com.lilac.constant.ApiKeyConstant.*;

/**
 * 开放接口密钥服务实现
 */
@Service
public class ApiKeyServiceImpl extends ServiceImpl<ApiKeyMapper, ApiKey> implements ApiKeyService {

    private static final Logger log = LoggerFactory.getLogger(ApiKeyServiceImpl.class);

    @Resource
    private UserInterfaceInfoService userInterfaceInfoService;

    /**
     * 为指定用户生成一对新的 accessKey/secretKey
     *
     * @param userId 用户 id
     * @return 含明文 secretKey 的 VO，仅此次可见
     */
    @Override
    public ApiKeyVO generate(Long userId) {
        if (userId == null) {
            throw new BusinessException(HttpsCodeEnum.NEED_LOGIN);
        }
        // 生成 accessKey 并校验是否碰撞，最多重试 5 次
        String accessKey;
        int attempt = 0;
        do {
            accessKey = ACCESS_KEY_PREFIX + URL_ENCODER.encodeToString(randomBytes(ACCESS_KEY_BYTES));
            attempt++;
            if (attempt > 5) {
                throw new BusinessException(HttpsCodeEnum.SYSTEM_ERROR, "密钥生成失败，请重试");
            }
        } while (exists(accessKey));
        String secretKey = URL_ENCODER.encodeToString(randomBytes(SECRET_KEY_BYTES));

        ApiKey apiKey = new ApiKey();
        apiKey.setUserId(userId);
        apiKey.setAccessKey(accessKey);
        apiKey.setSecreKey(secretKey);
        boolean saved = this.save(apiKey);
        if (!saved) {
            throw new BusinessException(HttpsCodeEnum.OPERATION_ERROR, "密钥保存失败");
        }
        // 为新用户初始化已上线接口的免费额度（幂等，失败不阻塞密钥发放）
        try {
            userInterfaceInfoService.initFreeQuotaForUser(userId);
        } catch (Exception e) {
            log.warn("initFreeQuotaForUser failed, userId={}", userId, e);
        }
        ApiKeyVO vo = new ApiKeyVO();
        BeanUtils.copyProperties(apiKey, vo);
        // 仅本次响应返回明文 secretKey
        vo.setSecreKey(secretKey);
        return vo;
    }

    /**
     * 获取指定用户的密钥列表
     *
     * @param userId 用户 id
     * @return 密钥列表，secretKey 已脱敏
     */
    @Override
    public List<ApiKeyVO> listByUser(Long userId) {
        if (userId == null) {
            throw new BusinessException(HttpsCodeEnum.NEED_LOGIN);
        }
        LambdaQueryWrapper<ApiKey> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApiKey::getUserId, userId).orderByDesc(ApiKey::getCreateTime);
        List<ApiKey> list = this.list(wrapper);
        return list.stream().map(this::toMaskedVO).collect(Collectors.toList());
    }

    /**
     * 删除指定用户的密钥
     *
     * @param id     密钥 id
     * @param userId 用户 id
     * @return 删除结果
     */
    @Override
    public boolean deleteByOwner(Long id, Long userId) {
        if (id == null || userId == null) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        ApiKey existing = this.getById(id);
        if (existing == null) {
            throw new BusinessException(HttpsCodeEnum.NOT_FOUND_ERROR);
        }
        if (!existing.getUserId().equals(userId)) {
            throw new BusinessException(HttpsCodeEnum.UNAUTHORIZED, "无权操作他人密钥");
        }
        return this.removeById(id);
    }

    /**
     * 根据 accessKey 查询启用中的密钥，用于签名校验
     *
     * @param accessKey 公钥
     * @return 启用中的密钥；若不存在或已禁用则返回 null
     */
    @Override
    public ApiKey getEnabledByAccessKey(String accessKey) {
        if (accessKey == null || accessKey.isEmpty()) {
            return null;
        }
        LambdaQueryWrapper<ApiKey> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApiKey::getAccessKey, accessKey);
        return this.getOne(wrapper);
    }

    /**
     * 判断 accessKey 是否已存在
     */
    private boolean exists(String accessKey) {
        LambdaQueryWrapper<ApiKey> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApiKey::getAccessKey, accessKey);
        return this.baseMapper.selectCount(wrapper) > 0;
    }

    /**
     * 获取指定长度的安全随机字节
     */
    private byte[] randomBytes(int len) {
        byte[] bytes = new byte[len];
        RANDOM.nextBytes(bytes);
        return bytes;
    }

    /**
     * 拷贝实体并对 secretKey 做脱敏
     */
    private ApiKeyVO toMaskedVO(ApiKey apiKey) {
        ApiKeyVO vo = new ApiKeyVO();
        BeanUtils.copyProperties(apiKey, vo);
        vo.setSecreKey(maskSecret(apiKey.getSecreKey()));
        return vo;
    }

    /**
     * secretKey 脱敏：前 4 位 + **** + 后 4 位
     */
    private String maskSecret(String secret) {
        if (secret == null || secret.length() <= 8) {
            return "****";
        }
        return secret.substring(0, 4) + "****" + secret.substring(secret.length() - 4);
    }
}
