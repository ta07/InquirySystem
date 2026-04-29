package top.yskc.inquiry.modules.inquiry.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 运输询价单主表实体
 */
@Data
@TableName("yc_inquiry_sheet")
@ApiModel(value = "运输询价单", description = "运输询价单主表")
public class YcInquirySheet implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("租户ID")
    private String tenantId;

    @NotBlank(message = "询价单编号不能为空")
    @ApiModelProperty("询价单编号")
    private String sheetNo;

    @NotBlank(message = "询价标题不能为空")
    @ApiModelProperty("询价标题")
    private String title;

    @ApiModelProperty("询价方式：1邀请询价 2公开询价 3竞价")
    private Integer inquiryType;

    @ApiModelProperty("出发省")
    private String originProvince;

    @ApiModelProperty("出发市")
    private String originCity;

    @ApiModelProperty("出发详细地址")
    private String originAddress;

    @ApiModelProperty("目的省")
    private String destProvince;

    @ApiModelProperty("目的市")
    private String destCity;

    @ApiModelProperty("目的详细地址")
    private String destAddress;

    @ApiModelProperty("期望提货时间")
    private LocalDateTime pickupTime;

    @ApiModelProperty("报价截止时间")
    private LocalDateTime quoteDeadline;

    @ApiModelProperty("时效等级：1经济 2标准 3特快 4冷链")
    private Integer deliveryType;

    @ApiModelProperty("是否易碎")
    private Integer isFragile;

    @ApiModelProperty("是否送货上门")
    private Integer needDelivery;

    @ApiModelProperty("保价金额")
    private BigDecimal insuredAmount;

    @ApiModelProperty("总重量(kg)")
    private BigDecimal totalWeight;

    @ApiModelProperty("总体积(m³)")
    private BigDecimal totalVolume;

    @ApiModelProperty("状态：1草稿 2待审批 3审批通过 4询价中 5报价截止 6比价中 7已中标 8已驳回 9已流标 10已废标 11已生成订单")
    private Integer status;

    @ApiModelProperty("备注")
    private String remark;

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

    @ApiModelProperty("是否已删除，1-是，0-否")
    private Integer isDeleted;

    @TableField(exist = false)
    @ApiModelProperty("货品明细列表")
    private List<YcInquirySheetDetail> detailList;

    @TableField(exist = false)
    @ApiModelProperty("邀请承运商ID列表（询价方式为1邀请询价时使用）")
    private List<Long> carrierIds;
}
