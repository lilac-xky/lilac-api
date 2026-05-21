package com.lilac.client;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.lilac.domain.User;
import com.lilac.utils.SignUtil;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * api调用
 */
@Data
@AllArgsConstructor
public class LilacApiClient {

    private final String accessKey;
    private final String secretKey;
    private final String endpoint;
    private final int connectTimeout;
    private final int readTimeout;

    /**
     * 模拟发送GET请求
     *
     * @param name 名字
     * @return 响应结果
     */
    public String getNameByGet(String name) {
        HashMap<String, Object> paramMap = new HashMap<>();
        paramMap.put("name", name);
        return HttpUtil.get(endpoint + "/api/name/", paramMap);
    }

    /**
     * 模拟发送POST请求
     *
     * @param name 名字
     * @return 响应结果
     */
    public String getNameByPost(String name) {
        // 可以单独传入http参数，这样参数会自动做URL编码，拼接在URL中
        HashMap<String, Object> paramMap = new HashMap<>();
        paramMap.put("name", name);
        return HttpUtil.post(endpoint + "/api/", paramMap);
    }

    /**
     * 模拟发送POST请求
     *
     * @param user 用户
     * @return 响应结果
     */
    public String getUserNameByPost(User user) {
        String json = JSONUtil.toJsonStr(user);
        String url = endpoint + "/api/name/user";
        try (HttpResponse response = HttpRequest.post(url)
                .addHeaders(getHeaders(json))
                .body(json)
                .execute()) {
            if (response.isOk()) {
                return response.body();
            }
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
        return "fail";
    }

    /**
     * 获取请求头
     *
     * @param body 请求体
     * @return 请求头
     */
    private Map<String, String> getHeaders(String body) throws UnsupportedEncodingException {
        Map<String, String> header = new HashMap<>();
        header.put("accessKey", accessKey);
        header.put("sign", SignUtil.getSign(body, secretKey));
        // 防止中文乱码
        header.put("body", URLEncoder.encode(body, StandardCharsets.UTF_8.name()));
        header.put("nonce", RandomUtil.randomNumbers(5));
        header.put("timestamp", String.valueOf(System.currentTimeMillis()));
        return header;
    }
}
