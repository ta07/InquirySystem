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
 * 承运商车辆档案实体
 */
@Data
@TableName("yc_inquiry_carrier_vehicle")
@ApiModel(value = "承运商车辆", description = "承运商车辆档案表")
public class YcInquiryCarrierVehicle implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("承运商ID")
    private Long carrierId;

    @ApiModelProperty("车牌号")
    private String plateNumber;

    @ApiModelProperty("车型")
    private String vehicleType;

    @ApiModelProperty("载重(kg)")
    private BigDecimal loadCapacity;

    @ApiModelProperty("容积(m³)")
    private BigDecimal volumeCapacity;

    @ApiModelProperty("车辆状态：1可用 2维修中 3已报废")
    private Integer vehicleStatus;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("修改时间")
    private LocalDateTime updateTime;
}
