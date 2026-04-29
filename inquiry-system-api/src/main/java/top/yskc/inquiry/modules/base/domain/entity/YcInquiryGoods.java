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
 * 货品主数据实体
 */
@Data
@TableName("yc_inquiry_goods")
@ApiModel(value = "货品", description = "货品主数据表")
public class YcInquiryGoods implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("租户ID")
    private String tenantId;

    @NotBlank(message = "货品编码不能为空")
    @ApiModelProperty("货品编码")
    private String goodsCode;

    @NotBlank(message = "货品名称不能为空")
    @ApiModelProperty("货品名称")
    private String goodsName;

    @ApiModelProperty("分类ID")
    private Long categoryId;

    @ApiModelProperty("品牌")
    private String brand;

    @ApiModelProperty("规格型号")
    private String spec;

    @ApiModelProperty("计量单位")
    private String unit;

    @ApiModelProperty("单件重量(kg)")
    private BigDecimal weight;

    @ApiModelProperty("单件体积(m³)")
    private BigDecimal volume;

    @ApiModelProperty("是否易碎品 1是 0否")
    private Integer isFragile;

    @ApiModelProperty("是否液体 1是 0否")
    private Integer isLiquid;

    @ApiModelProperty("存储温度要求")
    private String storageTemp;

    @ApiModelProperty("参考单价")
    private BigDecimal referencePrice;

    @ApiModelProperty("货品描述")
    private String description;

    @ApiModelProperty("货品图片")
    private String imageUrl;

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
