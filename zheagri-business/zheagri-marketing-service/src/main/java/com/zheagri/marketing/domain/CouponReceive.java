package com.zheagri.marketing.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_coupon_receive.
 */
@Data
@TableName("za_coupon_receive")
public class CouponReceive
{

    @TableId("receive_id")
    private Long receiveId;

    @TableField("coupon_id")
    private Long couponId;

    @TableField("account_id")
    private Long accountId;

    @TableField("order_id")
    private Long orderId;

    @TableField("status")
    private String status;

    @TableField("receive_time")
    private LocalDateTime receiveTime;

    @TableField("use_time")
    private LocalDateTime useTime;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_deleted")
    private Integer isDeleted;
}
