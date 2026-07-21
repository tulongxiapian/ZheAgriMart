package com.zheagri.settlement.domain;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity for za_settlement_bill.
 */
@Data
@TableName("za_settlement_bill")
public class SettlementBill
{
    @TableId("bill_id")
    private Long billId;

    private String billNo;

    private Long sellerId;

    private String settlementPeriod;

    private BigDecimal orderAmount;

    private BigDecimal refundAmount;

    private BigDecimal commissionAmount;

    private BigDecimal settlementAmount;

    private String billStatus;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    private Integer isDeleted;

}
