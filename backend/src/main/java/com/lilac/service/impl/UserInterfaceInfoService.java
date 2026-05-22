package com.lilac.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lilac.domain.entity.UserInterfaceInfo;
import com.lilac.domain.vo.UserInterfaceInfoVO;

import java.util.List;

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

    /**
     * 联表分页查询（管理端）
     */
    Page<UserInterfaceInfoVO> listVOPage(long current, long size,
                                        UserInterfaceInfoVO query,
                                        String userKeyword, String interfaceKeyword);

    /**
     * 当前用户的全部配额（联表）
     */
    List<UserInterfaceInfoVO> listMyVO(long userId);

    /**
     * 为用户初始化所有"已上线"接口的免费额度（幂等）
     *
     * @return 新插入的行数
     */
    int initFreeQuotaForUser(long userId);
}
