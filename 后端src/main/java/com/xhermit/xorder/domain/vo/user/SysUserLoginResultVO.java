package com.xhermit.xorder.domain.vo.user;

import com.xhermit.xorder.domain.vo.common.ResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户登录响应结果VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "SysUserLoginResultVO", description = "用户登录响应结果")
public class SysUserLoginResultVO extends ResultVO<SysUserRespVO> {
    // 继承自ResultVO，无需额外字段
}