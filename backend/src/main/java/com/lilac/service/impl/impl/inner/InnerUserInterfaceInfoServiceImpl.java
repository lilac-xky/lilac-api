package com.lilac.service.impl.impl.inner;

import com.lilac.service.InnerUserInterfaceInfoService;
import com.lilac.service.impl.impl.UserInterfaceInfoServiceImpl;
import jakarta.annotation.Resource;
import org.apache.dubbo.config.annotation.DubboService;

@DubboService
public class InnerUserInterfaceInfoServiceImpl implements InnerUserInterfaceInfoService {

    @Resource
    private UserInterfaceInfoServiceImpl userInterfaceInfoService;

    /**
     * 是否还有调用次数
     *
     * @param userId          用户id
     * @param interfaceInfoId 接口id
     * @return boolean
     */
    @Override
    public boolean hasInvokeNum(long userId, long interfaceInfoId) {
        return userInterfaceInfoService.hasInvokeNum(userId, interfaceInfoId);
    }

    /**
     * 根据userId、interfaceInfoId计数
     *
     * @param userId          用户id
     * @param interfaceInfoId 接口id
     * @return boolean
     */
    @Override
    public boolean invokeInterfaceCount(long userId, long interfaceInfoId) {
        return userInterfaceInfoService.invokeInterfaceCount(userId, interfaceInfoId);
    }
}
