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
 * 运输订单主表实体
 */
@Data
@TableName("yc_inquiry_transport_order")
@ApiModel(value = "运输订单", description = "运输订单主表")
public class YcInquiryTransportOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("租户ID")
    private String tenantId;

    @ApiModelProperty("订单编号")
    private String orderNo;

    @ApiModelProperty("来源询价单ID")
    private Long sheetId;

    @ApiModelProperty("承运商ID")
    private Long carrierId;

    @ApiModelProperty("订单总运费")
    private BigDecimal totalAmount;

    @ApiModelProperty("状态：1待确认 2已确认 3已提货 4运输中 5已签收 6已关闭")
    private Integer status;

    @ApiModelProperty("实际提货时间")
    private LocalDateTime pickupTime;

    @ApiModelProperty("签收时间")
    private LocalDateTime signTime;

    @ApiModelProperty("物流跟踪号")
    private String trackingNo;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("创建人")
    private Long createUser;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("修改人")
    private Long updateUser;

    @ApiModelProperty("修改时间")
    private LocalDateTime updateTime;

    @ApiModelProperty("是否已删除，1-是，0-否")
    private Integer isDeleted;
}
