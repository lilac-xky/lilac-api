package com.lilac.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lilac.domain.entity.UserInterfaceInfo;
import com.lilac.domain.vo.UserInterfaceInfoVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户接口信息 Mapper
 */
public interface UserInterfaceInfoMapper extends BaseMapper<UserInterfaceInfo> {

    /**
     * 联表分页查询：user_interface_info + user + interface_info
     */
    IPage<UserInterfaceInfoVO> selectVOPage(Page<UserInterfaceInfoVO> page,
                                            @Param("query") UserInterfaceInfoVO query,
                                            @Param("userKeyword") String userKeyword,
                                            @Param("interfaceKeyword") String interfaceKeyword);

    /**
     * 按 userId 查询当前用户的全部配额
     */
    List<UserInterfaceInfoVO> selectVOByUserId(@Param("userId") Long userId);
}
