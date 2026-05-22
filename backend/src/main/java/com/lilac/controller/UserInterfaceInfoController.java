package com.lilac.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lilac.common.DeleteRequest;
import com.lilac.constant.CommonConstant;
import com.lilac.domain.dto.userInterfaceInfo.UserInterfaceInfoAddRequest;
import com.lilac.domain.dto.userInterfaceInfo.UserInterfaceInfoQueryRequest;
import com.lilac.domain.dto.userInterfaceInfo.UserInterfaceInfoUpdateRequest;
import com.lilac.domain.entity.User;
import com.lilac.domain.entity.UserInterfaceInfo;
import com.lilac.domain.result.Result;
import com.lilac.domain.vo.UserInterfaceInfoVO;
import com.lilac.enums.HttpsCodeEnum;
import com.lilac.exception.BusinessException;
import com.lilac.manager.auth.anotation.SaAdminAuth;
import com.lilac.service.impl.UserInterfaceInfoService;
import com.lilac.service.impl.UserService;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户接口关系接口
 */
@RestController
@RequestMapping("/userInterfaceInfo")
public class UserInterfaceInfoController {

	@Resource
	private UserInterfaceInfoService userInterfaceInfoService;
	@Resource
	private UserService userService;

	/**
	 * 添加
	 *
	 * @param userInterfaceInfoAddRequest 接口关系添加参数
	 * @return 添加结果
	 */
	@PostMapping("/add")
	@SaAdminAuth
	public Result<Long> addUserInterfaceInfo(@RequestBody UserInterfaceInfoAddRequest userInterfaceInfoAddRequest) {
		if (userInterfaceInfoAddRequest == null) {
			throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
		}
		UserInterfaceInfo userInterfaceInfo = new UserInterfaceInfo();
		BeanUtils.copyProperties(userInterfaceInfoAddRequest, userInterfaceInfo);
		// 校验
		userInterfaceInfoService.validUserInterfaceInfo(userInterfaceInfo, true);
		// 管理员可以为任意用户分配；未指定 userId 时使用当前登录用户
		if (userInterfaceInfo.getUserId() == null || userInterfaceInfo.getUserId() <= 0) {
			User loginUser = userService.getLoginUser();
			userInterfaceInfo.setUserId(loginUser.getId());
		}
		boolean result = userInterfaceInfoService.save(userInterfaceInfo);
		if (!result) {
			throw new BusinessException(HttpsCodeEnum.OPERATION_ERROR);
		}
		long newUserInterfaceInfoId = userInterfaceInfo.getId();
		return Result.success(newUserInterfaceInfoId);
	}

	/**
	 * 删除
	 *
	 * @param deleteRequest 删除参数
	 * @return 删除结果
	 */
	@PostMapping("/delete")
	public Result<Boolean> deleteUserInterfaceInfo(@RequestBody DeleteRequest deleteRequest) {
		if (deleteRequest == null || deleteRequest.getId() <= 0) {
			throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
		}
		User user = userService.getLoginUser();
		long id = deleteRequest.getId();
		// 判断是否存在
		UserInterfaceInfo oldUserInterfaceInfo = userInterfaceInfoService.getById(id);
		if (oldUserInterfaceInfo == null) {
			throw new BusinessException(HttpsCodeEnum.NOT_FOUND_ERROR);
		}
		// 仅本人或管理员可删除
		if (!oldUserInterfaceInfo.getUserId().equals(user.getId()) && !userService.isAdmin()) {
			throw new BusinessException(HttpsCodeEnum.UNAUTHORIZED);
		}
		boolean b = userInterfaceInfoService.removeById(id);
		return Result.success(b);
	}


	/**
	 * 修改
	 *
	 * @param userInterfaceInfoUpdateRequest 修改参数
	 * @return 修改结果
	 */
	@PostMapping("/update")
	public Result<Boolean> updateUserInterfaceInfo(@RequestBody UserInterfaceInfoUpdateRequest userInterfaceInfoUpdateRequest) {
		if (userInterfaceInfoUpdateRequest == null || userInterfaceInfoUpdateRequest.getId() <= 0) {
			throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
		}
		UserInterfaceInfo userInterfaceInfo = new UserInterfaceInfo();
		BeanUtils.copyProperties(userInterfaceInfoUpdateRequest, userInterfaceInfo);
		// 参数校验
		userInterfaceInfoService.validUserInterfaceInfo(userInterfaceInfo, false);
		User user = userService.getLoginUser();
		long id = userInterfaceInfoUpdateRequest.getId();
		// 判断是否存在
		UserInterfaceInfo oldUserInterfaceInfo = userInterfaceInfoService.getById(id);
		if (oldUserInterfaceInfo == null) {
			throw new BusinessException(HttpsCodeEnum.NOT_FOUND_ERROR);
		}
		// 仅本人或管理员可修改
		if (!oldUserInterfaceInfo.getUserId().equals(user.getId()) && !userService.isAdmin()) {
			throw new BusinessException(HttpsCodeEnum.UNAUTHORIZED);
		}
		boolean result = userInterfaceInfoService.updateById(userInterfaceInfo);
		return Result.success(result);
	}


	/**
	 * 根据id获取
	 *
	 * @param id id
	 * @return 获取结果
	 */
	@GetMapping("/get")
	public Result<UserInterfaceInfo> getUserInterfaceInfoById(long id) {
		if (id <= 0) {
			throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
		}
		UserInterfaceInfo userInterfaceInfo = userInterfaceInfoService.getById(id);
		return Result.success(userInterfaceInfo);
	}


	/**
	 * 获取列表
	 *
	 * @param userInterfaceInfoQueryRequest 查询参数
	 * @return 获取结果
	 */
	@PostMapping("/list")
	@SaAdminAuth
	public Result<List<UserInterfaceInfo>> listUserInterfaceInfo(@RequestBody UserInterfaceInfoQueryRequest userInterfaceInfoQueryRequest) {
		UserInterfaceInfo userInterfaceInfoQuery = new UserInterfaceInfo();
		if (userInterfaceInfoQueryRequest != null) {
			BeanUtils.copyProperties(userInterfaceInfoQueryRequest, userInterfaceInfoQuery);
		}
		QueryWrapper<UserInterfaceInfo> queryWrapper = new QueryWrapper<>(userInterfaceInfoQuery);
		List<UserInterfaceInfo> userInterfaceInfoList = userInterfaceInfoService.list(queryWrapper);
		return Result.success(userInterfaceInfoList);
	}


	/**
	 * 获取分页列表
	 *
	 * @param userInterfaceInfoQueryRequest 获取分页参数
	 * @return 获取结果
	 */
	@GetMapping("/list/page")
	public Result<Page<UserInterfaceInfo>> listUserInterfaceInfoByPage(UserInterfaceInfoQueryRequest userInterfaceInfoQueryRequest) {
		if (userInterfaceInfoQueryRequest == null) {
			throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
		}
		UserInterfaceInfo userInterfaceInfoQuery = new UserInterfaceInfo();
		BeanUtils.copyProperties(userInterfaceInfoQueryRequest, userInterfaceInfoQuery);
		long current = userInterfaceInfoQueryRequest.getCurrent();
		long size = userInterfaceInfoQueryRequest.getPageSize();
		String sortField = userInterfaceInfoQueryRequest.getSortField();
		String sortOrder = userInterfaceInfoQueryRequest.getSortOrder();
		// 限制爬虫
		if (size > 50) {
			throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
		}
		QueryWrapper<UserInterfaceInfo> queryWrapper = new QueryWrapper<>(userInterfaceInfoQuery);
		queryWrapper.orderBy(StringUtils.isNotBlank(sortField),
				CommonConstant.SORT_ORDER_ASC.equals(sortOrder), sortField);
		Page<UserInterfaceInfo> userInterfaceInfoPage = userInterfaceInfoService.page(new Page<>(current, size), queryWrapper);
		return Result.success(userInterfaceInfoPage);
	}


	/**
	 * 分页获取联表列表（联表 user + interface_info，管理端）
	 *
	 * @param req 查询参数
	 * @return 联表后的分页结果
	 */
	@PostMapping("/list/page/vo")
	@SaAdminAuth
	public Result<Page<UserInterfaceInfoVO>> listUserInterfaceInfoVOByPage(@RequestBody UserInterfaceInfoQueryRequest req) {
		if (req == null) {
			throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
		}
		long current = req.getCurrent();
		long size = req.getPageSize();
		if (size > 50) {
			throw new BusinessException(HttpsCodeEnum.PARAMS_ERROR);
		}
		UserInterfaceInfoVO query = new UserInterfaceInfoVO();
		query.setId(req.getId());
		query.setUserId(req.getUserId());
		query.setInterfaceInfoId(req.getInterfaceInfoId());
		query.setStatus(req.getStatus());
		Page<UserInterfaceInfoVO> page = userInterfaceInfoService.listVOPage(
				current, size, query, req.getUserKeyword(), req.getInterfaceKeyword());
		return Result.success(page);
	}


	/**
	 * 当前登录用户的接口调用情况列表
	 *
	 * @return 当前用户的全部配额记录（联表后的视图对象）
	 */
	@GetMapping("/my/list")
	public Result<List<UserInterfaceInfoVO>> listMyUserInterfaceInfo() {
		User loginUser = userService.getLoginUser();
		return Result.success(userInterfaceInfoService.listMyVO(loginUser.getId()));
	}

}