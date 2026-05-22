package com.lilac.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户接口关系视图对象（联表 user + interface_info）
 */
@Data
public class UserInterfaceInfoVO implements Serializable {

    private Long id;

    private Long userId;

    private Long interfaceInfoId;

    private Integer totalNum;

    private Integer leftNum;

    /** 0-正常，1-禁用 */
    private Integer status;

    private Date createTime;

    private Date updateTime;

    /** 用户账号（来自 user 表） */
    private String userAccount;

    /** 用户昵称（来自 user 表） */
    private String username;

    /** 接口名称（来自 interface_info 表） */
    private String interfaceName;

    /** 接口地址 */
    private String interfaceUrl;

    /** 请求方式 */
    private String interfaceMethod;

    /** 接口状态（0-下线，1-上线） */
    private Integer interfaceStatus;

    private static final long serialVersionUID = 1L;
}
