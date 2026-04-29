package top.yskc.inquiry.modules.base.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 承运商主数据实体
 */
@Data
@TableName("yc_inquiry_carrier")
@ApiModel(value = "承运商", description = "承运商主数据表")
public class YcInquiryCarrier implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("租户ID")
    private String tenantId;

    @NotBlank(message = "承运商编码不能为空")
    @ApiModelProperty("承运商编码")
    private String carrierCode;

    @NotBlank(message = "承运商名称不能为空")
    @ApiModelProperty("承运商名称")
    private String carrierName;

    @ApiModelProperty("类型：1专线物流 2快递 3三方平台 4个体司机")
    private Integer carrierType;

    @ApiModelProperty("统一社会信用代码")
    private String creditCode;

    @ApiModelProperty("联系人")
    private String contactName;

    @ApiModelProperty("联系人电话")
    private String contactPhone;

    @ApiModelProperty("地址")
    private String address;

    @ApiModelProperty("开户行")
    private String bankName;

    @ApiModelProperty("银行账号")
    private String bankAccount;

    @ApiModelProperty("资质附件URL")
    private String qualificationUrl;

    @ApiModelProperty("合作状态：1潜在 2合作中 3暂停 4黑名单")
    private Integer cooperationStatus;

    @ApiModelProperty("评级 A/B/C/D")
    private String rating;

    @ApiModelProperty("历史准时率(%)")
    private BigDecimal ontimeRate;

    @ApiModelProperty("历史货损率(%)")
    private BigDecimal damageRate;

    @ApiModelProperty("创建人")
    private Long createUser;

    @ApiModelProperty("创建部门")
    private Long createDept;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("修改人")
    private Long updateUser;

    @ApiModelProperty("修改时间")
    private LocalDateTime updateTime;

    @ApiModelProperty("状态，1-有效，0-无效")
    private Integer status;

    @ApiModelProperty("是否已删除，1-是，0-否")
    private Integer isDeleted;
}
