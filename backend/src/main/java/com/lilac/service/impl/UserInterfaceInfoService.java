package com.lilac.service.impl;

import com.lilac.domain.entity.UserInterfaceInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 用户接口关系服务
 */
public interface UserInterfaceInfoService extends IService<UserInterfaceInfo> {

    /**
     * 校验
     *
     * @param userInterfaceInfo 接口关系
     * @param add 是否校验
     */
    void validUserInterfaceInfo(UserInterfaceInfo userInterfaceInfo, boolean add);

    /**
     * 调用接口次数
     *
     * @param userId 用户id
     * @param interfaceInfoId 接口id
     * @return 调用结果
     */
    boolean invokeInterfaceCount(long userId, long interfaceInfoId);

    boolean hasInvokeNum(long userId, long interfaceInfoId);
}
