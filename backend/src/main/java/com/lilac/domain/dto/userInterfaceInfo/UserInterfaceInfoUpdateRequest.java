package com.lilac.domain.dto.userInterfaceInfo;

import lombok.Data;

import java.io.Serializable;

/**
 * 更新接口信息参数
 */
@Data
public class UserInterfaceInfoUpdateRequest implements Serializable {

    /**
     * 主键
     */
    private Long id;

    /**
     * 接口Id
     */
    private Long interfaceInfoId;

    /**
     * 总调用次数
     */
    private Integer totalNum;

    /**
     * 剩余调用次数
     */
    private Integer leftNum;

    /**
     * 0-正常 ，1-禁用
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}
