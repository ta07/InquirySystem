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
 * 运输询价单货品明细实体
 */
@Data
@TableName("yc_inquiry_sheet_detail")
@ApiModel(value = "询价单货品明细", description = "运输询价单货品明细表")
public class YcInquirySheetDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("询价单ID")
    private Long sheetId;

    @ApiModelProperty("货品ID")
    private Long goodsId;

    @ApiModelProperty("数量")
    private BigDecimal quantity;

    @ApiModelProperty("单位")
    private String unit;

    @ApiModelProperty("行重量(kg)")
    private BigDecimal weight;

    @ApiModelProperty("行体积(m³)")
    private BigDecimal volume;

    @ApiModelProperty("行备注")
    private String remark;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("修改时间")
    private LocalDateTime updateTime;
}
