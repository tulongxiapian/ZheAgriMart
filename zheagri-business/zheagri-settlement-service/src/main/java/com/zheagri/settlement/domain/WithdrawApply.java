package com.zheagri.settlement.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_withdraw_apply.
 */
@Data
@TableName("za_withdraw_apply")
public class WithdrawApply
{

    @TableId("withdraw_id")
    private Long withdrawId;

    @TableField("withdraw_no")
    private String withdrawNo;

    @TableField("seller_id")
    private Long sellerId;

    @TableField("withdraw_amount")
    private BigDecimal withdrawAmount;

    @TableField("bank_name")
    private String bankName;

    @TableField("bank_account")
    private String bankAccount;

    @TableField("account_name")
    private String accountName;

    @TableField("audit_status")
    private String auditStatus;

    @TableField("audit_remark")
    private String auditRemark;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_deleted")
    private Integer isDeleted;
}
