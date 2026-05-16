package com.lilac.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 通用 id 请求
 */
@Data
public class IdRequest implements Serializable {
    /**
     * id
     */
    private Long id;

    private static final long serialVersionUID = 1L;
}