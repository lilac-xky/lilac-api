package com.lilac.utils;

import cn.hutool.crypto.digest.DigestUtil;

/**
 * 签名工具类
 */
public class SignUtil {

	/**
	 * 获取签名
	 *
	 * @param body       请求体
	 * @param secretKey  密钥
	 * @return 签名
	 */
	public static String getSign(String body, String secretKey) {
		String content = body + "." + secretKey;
		return DigestUtil.md5Hex(content);
	}
}