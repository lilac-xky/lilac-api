package com.lilac.controller;

import com.lilac.common.DeleteRequest;
import com.lilac.domain.result.Result;
import com.lilac.domain.vo.ApiKeyVO;
import com.lilac.enums.HttpsCodeEnum;
import com.lilac.exception.BusinessException;
import com.lilac.manager.auth.StpKit;
import com.lilac.service.impl.ApiKeyService;
import com.lilac.utils.ThrowUtils;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 开放接口密钥
 */
@RestController
@RequestMapping("/user/apiKey")
public class ApiKeyController {

    @Resource
    private ApiKeyService apiKeyService;

    /**
     * 生成密钥
     *
     * @return 含明文 secretKey 的 VO，仅本次返回
     */
    @PostMapping("/generate")
    public Result<ApiKeyVO> generateApiKey() {
        Long userId = currentUserId();
        ApiKeyVO vo = apiKeyService.generate(userId);
        return Result.success(vo);
    }

    /**
     * 当前用户密钥列表
     *
     * @return 密钥列表，secretKey 已脱敏
     */
    @PostMapping("/list")
    public Result<List<ApiKeyVO>> listApiKeys() {
        Long userId = currentUserId();
        return Result.success(apiKeyService.listByUser(userId));
    }

    /**
     * 删除密钥
     *
     * @param deleteRequest 密钥删除参数
     * @return 删除结果
     */
    @PostMapping("/delete")
    public Result<Boolean> deleteApiKey(@RequestBody DeleteRequest deleteRequest) {
        ThrowUtils.throwIf(deleteRequest == null || deleteRequest.getId() == null, HttpsCodeEnum.PARAMS_ERROR);
        Long userId = currentUserId();
        boolean ok = apiKeyService.deleteByOwner(deleteRequest.getId(), userId);
        return Result.success(ok);
    }

    /**
     * 获取当前登录用户 id
     *
     * @return 用户 id
     */
    private Long currentUserId() {
        if (!StpKit.USER.isLogin()) {
            throw new BusinessException(HttpsCodeEnum.NEED_LOGIN);
        }
        return StpKit.USER.getLoginIdAsLong();
    }
}
