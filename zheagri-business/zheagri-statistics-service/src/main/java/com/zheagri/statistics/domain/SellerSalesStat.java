package com.zheagri.statistics.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_seller_sales_stat.
 */
@Data
@TableName("za_seller_sales_stat")
public class SellerSalesStat
{

    @TableId("stat_id")
    private Long statId;

    @TableField("stat_date")
    private LocalDate statDate;

    @TableField("seller_id")
    private Long sellerId;

    @TableField("shop_name")
    private String shopName;

    @TableField("order_count")
    private Integer orderCount;

    @TableField("sales_amount")
    private BigDecimal salesAmount;

    @TableField("settlement_amount")
    private BigDecimal settlementAmount;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_deleted")
    private Integer isDeleted;
}
