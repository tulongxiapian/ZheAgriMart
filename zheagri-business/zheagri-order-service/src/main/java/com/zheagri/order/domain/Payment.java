package com.zheagri.order.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_payment.
 */
@Data
@TableName("za_payment")
public class Payment
{

    @TableId("payment_id")
    private Long paymentId;

    @TableField("payment_no")
    private String paymentNo;

    @TableField("order_id")
    private Long orderId;

    @TableField("order_no")
    private String orderNo;

    @TableField("pay_channel")
    private String payChannel;

    @TableField("pay_amount")
    private BigDecimal payAmount;

    @TableField("pay_status")
    private String payStatus;

    @TableField("transaction_no")
    private String transactionNo;

    @TableField("pay_time")
    private LocalDateTime payTime;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_deleted")
    private Integer isDeleted;
}
