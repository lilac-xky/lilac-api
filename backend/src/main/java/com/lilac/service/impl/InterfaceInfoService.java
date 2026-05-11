package com.lilac.service.impl;

import com.lilac.domain.entity.InterfaceInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* 接口信息服务类
*/
public interface InterfaceInfoService extends IService<InterfaceInfo> {

    /**
     * 校验
     *
     * @param interfaceInfo 接口信息
     * @param add 是否为创建
     */
    void validInterfaceInfo(InterfaceInfo interfaceInfo, boolean add);
}
