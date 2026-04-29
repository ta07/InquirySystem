package top.yskc.inquiry.modules.system.web.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 登录响应 VO
 */
@Data
public class LoginVO {

    @ApiModelProperty("访问令牌")
    private String token;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("真实姓名")
    private String realName;

    @ApiModelProperty("头像")
    private String avatar;

    @ApiModelProperty("角色列表")
    private List<String> roles;

    @ApiModelProperty("权限列表")
    private List<String> permissions;
}
