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
 * 承运商运费报价明细实体
 */
@Data
@TableName("yc_inquiry_quote_detail")
@ApiModel(value = "运费报价明细", description = "承运商运费报价明细表")
public class YcInquiryQuoteDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("报价主表ID")
    private Long quoteId;

    @ApiModelProperty("询价单明细ID")
    private Long sheetDetailId;

    @ApiModelProperty("单价")
    private BigDecimal unitPrice;

    @ApiModelProperty("数量")
    private BigDecimal quantity;

    @ApiModelProperty("行总价")
    private BigDecimal totalPrice;

    @ApiModelProperty("行备注")
    private String remark;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("修改时间")
    private LocalDateTime updateTime;
}
