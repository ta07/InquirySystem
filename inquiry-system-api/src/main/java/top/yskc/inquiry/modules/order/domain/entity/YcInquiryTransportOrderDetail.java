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
 * 运输订单明细实体
 */
@Data
@TableName("yc_inquiry_transport_order_detail")
@ApiModel(value = "运输订单明细", description = "运输订单明细表")
public class YcInquiryTransportOrderDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("订单ID")
    private Long orderId;

    @ApiModelProperty("货品ID")
    private Long goodsId;

    @ApiModelProperty("数量")
    private BigDecimal quantity;

    @ApiModelProperty("重量(kg)")
    private BigDecimal weight;

    @ApiModelProperty("体积(m³)")
    private BigDecimal volume;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}
