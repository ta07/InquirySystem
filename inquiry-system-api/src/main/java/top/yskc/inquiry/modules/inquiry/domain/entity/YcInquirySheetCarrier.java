package top.yskc.inquiry.modules.inquiry.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 运输询价单邀请承运商关联实体
 */
@Data
@TableName("yc_inquiry_sheet_carrier")
@ApiModel(value = "询价单邀请承运商", description = "运输询价单邀请承运商关联表")
public class YcInquirySheetCarrier implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("询价单ID")
    private Long sheetId;

    @ApiModelProperty("承运商ID")
    private Long carrierId;

    @ApiModelProperty("邀请状态：1待确认 2已确认 3已拒绝")
    private Integer inviteStatus;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}
