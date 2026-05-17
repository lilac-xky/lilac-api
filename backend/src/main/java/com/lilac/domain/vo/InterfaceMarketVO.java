package com.lilac.domain.vo;

import lombok.Data;

/**
 * 接口市场展示视图
 */
@Data
public class InterfaceMarketVO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 名称
     */
    private String name;

    /**
     * 描述
     */
    private String description;

    /**
     * 接口地址
     */
    private String url;

    /**
     * 请求类型
     */
    private String method;
}

