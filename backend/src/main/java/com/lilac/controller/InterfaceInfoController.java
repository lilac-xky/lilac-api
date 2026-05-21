package com.lilac.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lilac.client.LilacApiClient;
import com.lilac.common.DeleteRequest;
import com.lilac.common.IdRequest;
import com.lilac.constant.CommonConstant;
import com.lilac.domain.dto.interfaceInfo.InterfaceInfoAddRequest;
import com.lilac.domain.dto.interfaceInfo.InterfaceInfoQueryRequest;
import com.lilac.domain.dto.interfaceInfo.InterfaceInfoUpdateRequest;
import com.lilac.domain.dto.interfaceInfo.InvokeInterfaceRequest;
import com.lilac.domain.entity.ApiKey;
import com.lilac.domain.entity.InterfaceInfo;
import com.lilac.domain.entity.User;
import com.lilac.domain.result.Result;
import com.lilac.domain.vo.InterfaceMarketVO;
import com.lilac.enums.HttpsCodeEnum;
import com.lilac.enums.InterfaceInfoStatusEnum;
import com.lilac.exception.BusinessException;
import com.lilac.manager.auth.anotation.SaAdminAuth;
import com.lilac.service.impl.ApiKeyService;
import com.lilac.service.impl.InterfaceInfoService;
import com.lilac.service.impl.UserService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 接口信息接口
 *
 */
@RestController
@RequestMapping("/interfaceInfo")
public class InterfaceInfoController {

    @Resource
    private InterfaceInfoService interfaceInfoService;
    @Resource
    private UserService userService;
    @Resource
    private LilacApiClient lilacApiClient;
    @Resource
    private ApiKeyService apiKeyService;

    /**
     * 创建
     *
     * @param interfaceInfoAddRequest 接口信息添加参数
     * @return 接口信息ID
     */
    @PostMapping("/add")
    public Result<Long> addInterfaceInfo(@RequestBody InterfaceInfoAddRequest interfaceInfoAddRequest) {
        if (interfaceInfoAddRequest == null) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        InterfaceInfo interfaceInfo = new InterfaceInfo();
        BeanUtils.copyProperties(interfaceInfoAddRequest, interfaceInfo);
        // 校验
        interfaceInfoService.validInterfaceInfo(interfaceInfo, true);
        User loginUser = userService.getLoginUser();
        interfaceInfo.setUserId(loginUser.getId());
        boolean result = interfaceInfoService.save(interfaceInfo);
        if (!result) {
            throw new BusinessException(HttpsCodeEnum.OPERATION_ERROR);
        }
        long newInterfaceInfoId = interfaceInfo.getId();
        return Result.success(newInterfaceInfoId);
    }

    /**
     * 删除
     *
     * @param deleteRequest 接口信息删除参数
     * @return 删除结果
     */
    @PostMapping("/delete")
    public Result<Boolean> deleteInterfaceInfo(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        User user = userService.getLoginUser();
        long id = deleteRequest.getId();
        // 判断是否存在
        InterfaceInfo oldInterfaceInfo = interfaceInfoService.getById(id);
        if (oldInterfaceInfo == null) {
            throw new BusinessException(HttpsCodeEnum.NOT_FOUND_ERROR);
        }
        // 仅本人或管理员可删除
        if (!oldInterfaceInfo.getUserId().equals(user.getId()) && !userService.isAdmin()) {
            throw new BusinessException(HttpsCodeEnum.UNAUTHORIZED);
        }
        boolean b = interfaceInfoService.removeById(id);
        return Result.success(b);
    }

    /**
     * 更新
     *
     * @param interfaceInfoUpdateRequest 更新接口信息参数
     * @return 更新结果
     */
    @PostMapping("/update")
    public Result<Boolean> updateInterfaceInfo(@RequestBody InterfaceInfoUpdateRequest interfaceInfoUpdateRequest) {
        if (interfaceInfoUpdateRequest == null || interfaceInfoUpdateRequest.getId() <= 0) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        InterfaceInfo interfaceInfo = new InterfaceInfo();
        BeanUtils.copyProperties(interfaceInfoUpdateRequest, interfaceInfo);
        // 参数校验
        interfaceInfoService.validInterfaceInfo(interfaceInfo, false);
        User user = userService.getLoginUser();
        long id = interfaceInfoUpdateRequest.getId();
        // 判断是否存在
        InterfaceInfo oldInterfaceInfo = interfaceInfoService.getById(id);
        if (oldInterfaceInfo == null) {
            throw new BusinessException(HttpsCodeEnum.NOT_FOUND_ERROR);
        }
        // 仅本人或管理员可修改
        if (!oldInterfaceInfo.getUserId().equals(user.getId()) && !userService.isAdmin()) {
            throw new BusinessException(HttpsCodeEnum.UNAUTHORIZED);
        }
        boolean result = interfaceInfoService.updateById(interfaceInfo);
        return Result.success(result);
    }

    /**
     * 根据 id 获取
     *
     * @param id 接口信息ID
     * @return 接口信息
     */
    @GetMapping("/get")
    public Result<InterfaceInfo> getInterfaceInfoById(long id) {
        if (id <= 0) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        InterfaceInfo interfaceInfo = interfaceInfoService.getById(id);
        return Result.success(interfaceInfo);
    }

    /**
     * 获取列表（仅管理员可使用）
     *
     * @param interfaceInfoQueryRequest 接口信息查询参数
     * @return 列表
     */
    @GetMapping("/list")
    @SaAdminAuth
    public Result<List<InterfaceInfo>> listInterfaceInfo(InterfaceInfoQueryRequest interfaceInfoQueryRequest) {
        InterfaceInfo interfaceInfoQuery = new InterfaceInfo();
        if (interfaceInfoQueryRequest != null) {
            BeanUtils.copyProperties(interfaceInfoQueryRequest, interfaceInfoQuery);
        }
        QueryWrapper<InterfaceInfo> queryWrapper = new QueryWrapper<>(interfaceInfoQuery);
        List<InterfaceInfo> interfaceInfoList = interfaceInfoService.list(queryWrapper);
        return Result.success(interfaceInfoList);
    }

    /**
     * 分页获取列表
     *
     * @param interfaceInfoQueryRequest 接口信息查询参数
     * @return 分页列表
     */
    @GetMapping("/list/page")
    public Result<Page<InterfaceInfo>> listInterfaceInfoByPage(InterfaceInfoQueryRequest interfaceInfoQueryRequest) {
        if (interfaceInfoQueryRequest == null) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        InterfaceInfo interfaceInfoQuery = new InterfaceInfo();
        BeanUtils.copyProperties(interfaceInfoQueryRequest, interfaceInfoQuery);
        long current = interfaceInfoQueryRequest.getCurrent();
        long size = interfaceInfoQueryRequest.getPageSize();
        String sortField = interfaceInfoQueryRequest.getSortField();
        String sortOrder = interfaceInfoQueryRequest.getSortOrder();
        String description = interfaceInfoQuery.getDescription();
        // description 需支持模糊搜索
        interfaceInfoQuery.setDescription(null);
        // 限制爬虫
        if (size > 50) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        QueryWrapper<InterfaceInfo> queryWrapper = new QueryWrapper<>(interfaceInfoQuery);
        queryWrapper.like(StringUtils.isNotBlank(description), "description", description);
        queryWrapper.orderBy(StringUtils.isNotBlank(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC), sortField);
        Page<InterfaceInfo> interfaceInfoPage = interfaceInfoService.page(new Page<>(current, size), queryWrapper);
        return Result.success(interfaceInfoPage);
    }

    /**
     * 接口市场分页列表
     *
     * @param interfaceInfoQueryRequest 接口信息查询参数，仅 current/pageSize/name 生效
     * @return 已上线接口的基本字段分页结果
     */
    @PostMapping("/marketList")
    public Result<Page<InterfaceMarketVO>> marketList(@RequestBody InterfaceInfoQueryRequest interfaceInfoQueryRequest) {
        if (interfaceInfoQueryRequest == null) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        long current = interfaceInfoQueryRequest.getCurrent();
        long size = interfaceInfoQueryRequest.getPageSize();
        if (size > 50) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        String name = interfaceInfoQueryRequest.getName();

        QueryWrapper<InterfaceInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", InterfaceInfoStatusEnum.ONLINE.getValue());
        queryWrapper.like(StringUtils.isNotBlank(name), "name", name);
        queryWrapper.orderByDesc("updateTime");
        Page<InterfaceInfo> page = interfaceInfoService.page(new Page<>(current, size), queryWrapper);

        Page<InterfaceMarketVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<InterfaceMarketVO> voList = page.getRecords().stream().map(info -> {
            InterfaceMarketVO vo = new InterfaceMarketVO();
            BeanUtils.copyProperties(info, vo);
            return vo;
        }).toList();
        result.setRecords(voList);
        return Result.success(result);
    }

    /**
     * 根据 id 获取接口市场详情
     *
     * @param id 接口信息ID
     * @return 已上线接口的基本字段
     */
    @GetMapping("/market/get")
    public Result<InterfaceMarketVO> getMarketDetail(long id) {
        if (id <= 0) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        InterfaceInfo info = interfaceInfoService.getById(id);
        if (info == null || info.getStatus() == null || info.getStatus() != InterfaceInfoStatusEnum.ONLINE.getValue()) {
            throw new BusinessException(HttpsCodeEnum.NOT_FOUND_ERROR);
        }
        InterfaceMarketVO vo = new InterfaceMarketVO();
        BeanUtils.copyProperties(info, vo);
        return Result.success(vo);
    }

    /**
     * 上线接口
     *
     * @param idRequest 接口信息ID
     * @return 上线结果
     */
    @PostMapping("/online")
    @SaAdminAuth
    public Result<Boolean> onlineInterfaceInfo(@RequestBody IdRequest idRequest) {
        if (idRequest == null || idRequest.getId() < 0) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        // 判断接口是否存在
        long id = idRequest.getId();
        InterfaceInfo oldInterfaceInfo = interfaceInfoService.getById(id);
        if (oldInterfaceInfo == null) {
            throw new BusinessException(HttpsCodeEnum.NOT_FOUND_ERROR);
        }
        // 判断接口是否能使用
        // TODO 根据测试地址来调用
        // 这里我先用固定的方法进行测试，后面来改
        com.lilac.domain.User user = new com.lilac.domain.User();
        user.setUsername("MARS");
        String name = lilacApiClient.getUserNameByPost(user);
        if (StrUtil.isBlank(name)) {
            throw new BusinessException(HttpsCodeEnum.SYSTEM_ERROR, "接口验证失败");
        }
        // 更新数据库
        InterfaceInfo interfaceInfo = new InterfaceInfo();
        interfaceInfo.setId(id);
        interfaceInfo.setStatus(InterfaceInfoStatusEnum.ONLINE.getValue());
        boolean isSuccessful = interfaceInfoService.updateById(interfaceInfo);
        return Result.success(isSuccessful);
    }

    /**
     * 下线接口
     *
     * @param idRequest 接口信息ID
     * @return 下线结果
     */
    @PostMapping("/offline")
    @SaAdminAuth
    public Result<Boolean> offlineInterfaceInfo(@RequestBody IdRequest idRequest) {
        if (idRequest == null || idRequest.getId() < 0) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        // 判断接口是否存在
        long id = idRequest.getId();
        InterfaceInfo oldInterfaceInfo = interfaceInfoService.getById(id);
        if (oldInterfaceInfo == null) {
            throw new BusinessException(HttpsCodeEnum.NOT_FOUND_ERROR);
        }
        // 更新数据库
        InterfaceInfo interfaceInfo = new InterfaceInfo();
        interfaceInfo.setId(id);
        interfaceInfo.setStatus(InterfaceInfoStatusEnum.OFFLINE.getValue());
        boolean isSuccessful = interfaceInfoService.updateById(interfaceInfo);
        return Result.success(isSuccessful);
    }

    /**
     * 测试调用接口
     *
     * @param invokeInterfaceRequest 测试调用参数
     * @return 测试结果
     */
    @PostMapping("/invoke")
    public Result<Object> invokeInterface(@RequestBody InvokeInterfaceRequest invokeInterfaceRequest) {
        if (invokeInterfaceRequest == null || invokeInterfaceRequest.getId() < 0) {
            throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
        }
        // 判断接口是否存在
        long id = invokeInterfaceRequest.getId();
        InterfaceInfo interfaceInfo = interfaceInfoService.getById(id);
        if (interfaceInfo == null) {
            throw new BusinessException(HttpsCodeEnum.NOT_FOUND_ERROR);
        }
        if (interfaceInfo.getStatus() != InterfaceInfoStatusEnum.ONLINE.getValue()) {
            throw new BusinessException(HttpsCodeEnum.SYSTEM_ERROR, "接口未上线");
        }
        // 得到当前用户
        User loginUser = userService.getLoginUser();
        QueryWrapper<ApiKey> apiKeyQueryWrapper = new QueryWrapper<>();
        apiKeyQueryWrapper.eq("userId", loginUser.getId());
        ApiKey apiKey = apiKeyService.getOne(apiKeyQueryWrapper);
//        String accessKey = apiKey.getAccessKey();
//        String secretKey = apiKey.getSecreKey();
//        LilacApiClient client = new LilacApiClient(accessKey, secretKey, "http://localhost:9091/api", 5000, 5000);
        // 先写死请求
        String userRequestParams = invokeInterfaceRequest.getRequestParams();
        com.lilac.domain.User user = JSONUtil.toBean(userRequestParams, com.lilac.domain.User.class);
        String result = lilacApiClient.getUserNameByPost(user);
        return Result.success(result);
    }

}
