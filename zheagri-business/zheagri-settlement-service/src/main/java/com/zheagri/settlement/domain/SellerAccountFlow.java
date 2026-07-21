package com.zheagri.settlement.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_seller_account_flow.
 */
@Data
@TableName("za_seller_account_flow")
public class SellerAccountFlow
{

    @TableId("flow_id")
    private Long flowId;

    @TableField("seller_id")
    private Long sellerId;

    @TableField("flow_no")
    private String flowNo;

    @TableField("business_no")
    private String businessNo;

    @TableField("flow_type")
    private String flowType;

    @TableField("amount")
    private BigDecimal amount;

    @TableField("balance_after")
    private BigDecimal balanceAfter;

    @TableField("remark")
    private String remark;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_deleted")
    private Integer isDeleted;
}
