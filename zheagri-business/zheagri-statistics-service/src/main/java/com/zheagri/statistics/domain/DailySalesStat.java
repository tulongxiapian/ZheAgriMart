package com.zheagri.statistics.domain;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity for za_daily_sales_stat.
 */
@Data
@TableName("za_daily_sales_stat")
public class DailySalesStat
{
    @TableId("stat_id")
    private Long statId;

    private LocalDate statDate;

    private Integer orderCount;

    private Integer payOrderCount;

    private BigDecimal salesAmount;

    private BigDecimal refundAmount;

    private Integer buyerCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    private Integer isDeleted;

}
