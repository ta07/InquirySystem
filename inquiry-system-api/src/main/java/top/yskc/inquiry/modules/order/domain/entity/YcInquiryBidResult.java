package top.yskc.inquiry.modules.order.domain.entity;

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
 * 中标结果实体
 */
@Data
@TableName("yc_inquiry_bid_result")
@ApiModel(value = "中标结果", description = "中标结果表")
public class YcInquiryBidResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("租户ID")
    private String tenantId;

    @ApiModelProperty("询价单ID")
    private Long sheetId;

    @ApiModelProperty("中标报价ID")
    private Long quoteId;

    @ApiModelProperty("中标金额")
    private BigDecimal bidAmount;

    @ApiModelProperty("选标原因")
    private String bidReason;

    @ApiModelProperty("中标时间")
    private LocalDateTime bidTime;

    @ApiModelProperty("创建人")
    private Long createUser;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}
