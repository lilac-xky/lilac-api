package com.lilac.domain.vo;

import lombok.Data;

import java.util.Date;

/**
 * 开放接口密钥视图
 */
@Data
public class ApiKeyVO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 调用方公钥
     */
    private String accessKey;

    /**
     * 调用方私钥，列表场景下已脱敏，仅生成时返回明文
     */
    private String secreKey;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}

