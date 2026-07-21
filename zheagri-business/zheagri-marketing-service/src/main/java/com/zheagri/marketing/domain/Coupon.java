package com.zheagri.marketing.domain;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity for za_coupon.
 */
@Data
@TableName("za_coupon")
public class Coupon
{
    @TableId("coupon_id")
    private Long couponId;

    private String couponName;

    private Long sellerId;

    private String couponType;

    private BigDecimal faceValue;

    private BigDecimal minAmount;

    private Integer totalQty;

    private Integer receivedQty;

    private Integer usedQty;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String status;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    private Integer isDeleted;

}
