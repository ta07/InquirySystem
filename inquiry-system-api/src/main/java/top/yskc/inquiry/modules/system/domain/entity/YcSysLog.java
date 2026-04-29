package top.yskc.inquiry.modules.system.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统操作日志实体
 */
@Data
@TableName("yc_sys_log")
@ApiModel(value = "系统操作日志", description = "系统操作日志表")
public class YcSysLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("租户ID")
    private String tenantId;

    @ApiModelProperty("日志类型")
    private String logType;

    @ApiModelProperty("日志标题")
    private String title;

    @ApiModelProperty("请求方法")
    private String method;

    @ApiModelProperty("请求URL")
    private String requestUrl;

    @ApiModelProperty("请求参数")
    private String requestParams;

    @ApiModelProperty("响应数据")
    private String responseData;

    @ApiModelProperty("IP地址")
    private String ip;

    @ApiModelProperty("执行时长(ms)")
    private Long executeTime;

    @ApiModelProperty("创建人")
    private Long createUser;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("是否已删除")
    private Integer isDeleted;
}
