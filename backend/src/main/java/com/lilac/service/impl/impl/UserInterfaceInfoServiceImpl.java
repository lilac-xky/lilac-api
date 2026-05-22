package com.lilac.service.impl.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lilac.domain.entity.InterfaceInfo;
import com.lilac.domain.entity.UserInterfaceInfo;
import com.lilac.domain.vo.UserInterfaceInfoVO;
import com.lilac.enums.HttpsCodeEnum;
import com.lilac.enums.InterfaceInfoStatusEnum;
import com.lilac.exception.BusinessException;
import com.lilac.mapper.UserInterfaceInfoMapper;
import com.lilac.service.impl.InterfaceInfoService;
import com.lilac.service.impl.UserInterfaceInfoService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户接口信息服务实现类
 */
@Service
public class UserInterfaceInfoServiceImpl extends ServiceImpl<UserInterfaceInfoMapper, UserInterfaceInfo> implements UserInterfaceInfoService{

    public static final int DEFAULT_FREE_QUOTA = 20;

    @Resource
    private InterfaceInfoService interfaceInfoService;

    /**
     * 校验
     *
     * @param userInterfaceInfo 接口关系
     * @param add 是否为创建
     */
    @Override
    public void validUserInterfaceInfo(UserInterfaceInfo userInterfaceInfo, boolean add) {
        if (userInterfaceInfo == null) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        // 创建时，接口 id 必传
        if (add) {
            if (userInterfaceInfo.getInterfaceInfoId() == null || userInterfaceInfo.getInterfaceInfoId() <= 0) {
                throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR, "接口不存在");
            }
        }
        if (userInterfaceInfo.getLeftNum() != null && userInterfaceInfo.getLeftNum() < 0) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR, "剩余次数小于0");
        }
    }

    /**
     * 调用接口次数
     *
     * @param userId 用户id
     * @param interfaceInfoId 接口id
     * @return 调用结果
     */
    @Override
    public boolean invokeInterfaceCount(long userId, long interfaceInfoId) {
        if (userId <= 0 || interfaceInfoId <= 0) {
            throw new BusinessException(HttpsCodeEnum.NOT_FOUND_ERROR);
        }
        LambdaUpdateWrapper<UserInterfaceInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UserInterfaceInfo::getUserId, userId)
                .eq(UserInterfaceInfo::getInterfaceInfoId, interfaceInfoId)
                .gt(UserInterfaceInfo::getLeftNum, 0)
                .setSql("left_num = left_num -1, total_num = total_num + 1");
        return update(updateWrapper);
    }

    /**
     * 是否还有调用次数
     *
     * @param userId 用户id
     * @param interfaceInfoId 接口id
     * @return 是否还有调用次数
     */
    @Override
    public boolean hasInvokeNum(long userId, long interfaceInfoId) {
        if (userId <= 0 || interfaceInfoId <= 0) {
            throw new BusinessException(HttpsCodeEnum.NOT_FOUND_ERROR);
        }
        LambdaUpdateWrapper<UserInterfaceInfo> queryWrapper = new LambdaUpdateWrapper<>();
        queryWrapper.eq(UserInterfaceInfo::getUserId, userId)
                .eq(UserInterfaceInfo::getInterfaceInfoId, interfaceInfoId)
                .gt(UserInterfaceInfo::getLeftNum, 0);
        return count(queryWrapper) > 0;
    }

    @Override
    public Page<UserInterfaceInfoVO> listVOPage(long current, long size,
                                                UserInterfaceInfoVO query,
                                                String userKeyword, String interfaceKeyword) {
        Page<UserInterfaceInfoVO> page = new Page<>(current, size);
        IPage<UserInterfaceInfoVO> result = baseMapper.selectVOPage(page, query, userKeyword, interfaceKeyword);
        return (Page<UserInterfaceInfoVO>) result;
    }

    @Override
    public List<UserInterfaceInfoVO> listMyVO(long userId) {
        if (userId <= 0) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        return baseMapper.selectVOByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int initFreeQuotaForUser(long userId) {
        if (userId <= 0) {
            return 0;
        }
        // 查询所有已上线接口
        LambdaQueryWrapper<InterfaceInfo> iw = new LambdaQueryWrapper<>();
        iw.eq(InterfaceInfo::getStatus, InterfaceInfoStatusEnum.ONLINE.getValue());
        List<InterfaceInfo> online = interfaceInfoService.list(iw);
        if (online == null || online.isEmpty()) {
            return 0;
        }
        // 该用户已分配的接口 id 集合
        LambdaQueryWrapper<UserInterfaceInfo> qw = new LambdaQueryWrapper<>();
        qw.eq(UserInterfaceInfo::getUserId, userId)
          .select(UserInterfaceInfo::getInterfaceInfoId);
        Set<Long> existing = list(qw).stream()
                .map(UserInterfaceInfo::getInterfaceInfoId)
                .collect(Collectors.toSet());
        // 仅补齐缺失的接口
        List<UserInterfaceInfo> toInsert = online.stream()
                .filter(i -> !existing.contains(i.getId()))
                .map(i -> {
                    UserInterfaceInfo r = new UserInterfaceInfo();
                    r.setUserId(userId);
                    r.setInterfaceInfoId(i.getId());
                    r.setTotalNum(0);
                    r.setLeftNum(DEFAULT_FREE_QUOTA);
                    r.setStatus(0);
                    return r;
                })
                .collect(Collectors.toList());
        if (toInsert.isEmpty()) {
            return 0;
        }
        saveBatch(toInsert);
        return toInsert.size();
    }
}
