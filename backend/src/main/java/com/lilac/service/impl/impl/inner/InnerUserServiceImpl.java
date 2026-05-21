package com.lilac.service.impl.impl.inner;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lilac.domain.entity.ApiKey;
import com.lilac.enums.HttpsCodeEnum;
import com.lilac.exception.BusinessException;
import com.lilac.mapper.ApiKeyMapper;
import com.lilac.service.InnerUserService;
import jakarta.annotation.Resource;
import org.apache.dubbo.config.annotation.DubboService;

/**
 * 内部用户服务
 */
@DubboService
public class InnerUserServiceImpl implements InnerUserService {

	@Resource
	private ApiKeyMapper apiKeyMapper;

	/**
	 * 根据accessKey查询用户
	 *
	 * @param accessKey accessKey
	 * @return User
	 */
	@Override
	public ApiKey getInvokeUser(String accessKey) {
		if (StrUtil.isBlank(accessKey)) {
			throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
		}
		LambdaQueryWrapper<ApiKey> lambdaQueryWrapper = new LambdaQueryWrapper<>();
		lambdaQueryWrapper.eq(ApiKey::getAccessKey, accessKey);
		return apiKeyMapper.selectOne(lambdaQueryWrapper);
	}
}