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
 * Entity for za_product_sales_rank.
 */
@Data
@TableName("za_product_sales_rank")
public class ProductSalesRank
{

    @TableId("rank_id")
    private Long rankId;

    @TableField("stat_date")
    private LocalDate statDate;

    @TableField("product_id")
    private Long productId;

    @TableField("product_name")
    private String productName;

    @TableField("sale_qty")
    private Integer saleQty;

    @TableField("sales_amount")
    private BigDecimal salesAmount;

    @TableField("rank_no")
    private Integer rankNo;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_deleted")
    private Integer isDeleted;
}
