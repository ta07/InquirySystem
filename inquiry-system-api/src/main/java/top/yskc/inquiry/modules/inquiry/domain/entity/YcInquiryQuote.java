package top.yskc.inquiry.modules.inquiry.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 承运商运费报价主表实体
 */
@Data
@TableName("yc_inquiry_quote")
@ApiModel(value = "运费报价", description = "承运商运费报价主表")
public class YcInquiryQuote implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("租户ID")
    private String tenantId;

    @ApiModelProperty("询价单ID")
    private Long sheetId;

    @ApiModelProperty("承运商ID")
    private Long carrierId;

    @ApiModelProperty("基础运费")
    private BigDecimal baseFreight;

    @ApiModelProperty("燃油附加费")
    private BigDecimal fuelSurcharge;

    @ApiModelProperty("保价费")
    private BigDecimal insuranceFee;

    @ApiModelProperty("送货上门费")
    private BigDecimal deliveryFee;

    @ApiModelProperty("温控附加费")
    private BigDecimal tempControlFee;

    @ApiModelProperty("易碎品附加费")
    private BigDecimal fragileFee;

    @ApiModelProperty("偏远地区附加费")
    private BigDecimal remoteFee;

    @ApiModelProperty("其他费用")
    private BigDecimal otherFee;

    @ApiModelProperty("其他费用名称")
    private String otherFeeName;

    @ApiModelProperty("运费总价")
    private BigDecimal totalAmount;

    @ApiModelProperty("税率")
    private BigDecimal taxRate;

    @ApiModelProperty("承诺时效(小时)")
    private Integer transitTime;

    @ApiModelProperty("报价备注")
    private String remark;

    @ApiModelProperty("状态：1草稿 2已提交 3已撤回 4已中标")
    private Integer status;

    @ApiModelProperty("报价时间")
    private LocalDateTime quoteTime;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("修改时间")
    private LocalDateTime updateTime;
}
