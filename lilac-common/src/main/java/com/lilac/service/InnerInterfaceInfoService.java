package com.lilac.service;

import com.lilac.domain.entity.InterfaceInfo;

/**
 * 内部接口服务
 */
public interface InnerInterfaceInfoService {

	/**
	 * 根据path、method查询接口信息
	 *
	 * @param path   请求路径
	 * @param method 请求方法
	 * @return InterfaceInfo
	 */
	InterfaceInfo getInvokeInterfaceInfo(String path, String method);
}