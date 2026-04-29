package top.yskc.inquiry.modules.base.domain.entity;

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
 * 承运商线路覆盖实体
 */
@Data
@TableName("yc_inquiry_carrier_route")
@ApiModel(value = "承运商线路", description = "承运商线路覆盖表")
public class YcInquiryCarrierRoute implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("承运商ID")
    private Long carrierId;

    @ApiModelProperty("出发省")
    private String originProvince;

    @ApiModelProperty("出发市")
    private String originCity;

    @ApiModelProperty("出发区/县")
    private String originDistrict;

    @ApiModelProperty("目的省")
    private String destProvince;

    @ApiModelProperty("目的市")
    private String destCity;

    @ApiModelProperty("目的区/县")
    private String destDistrict;

    @ApiModelProperty("时效(小时)")
    private Integer transitTime;

    @ApiModelProperty("线路基准价")
    private BigDecimal basePrice;

    @ApiModelProperty("是否默认线路")
    private Integer isDefault;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("修改时间")
    private LocalDateTime updateTime;
}
