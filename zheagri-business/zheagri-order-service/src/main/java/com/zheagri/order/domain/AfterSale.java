package com.zheagri.order.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_after_sale.
 */
@Data
@TableName("za_after_sale")
public class AfterSale
{

    @TableId("after_sale_id")
    private Long afterSaleId;

    @TableField("after_sale_no")
    private String afterSaleNo;

    @TableField("order_id")
    private Long orderId;

    @TableField("order_item_id")
    private Long orderItemId;

    @TableField("account_id")
    private Long accountId;

    @TableField("seller_id")
    private Long sellerId;

    @TableField("after_sale_type")
    private String afterSaleType;

    @TableField("reason")
    private String reason;

    @TableField("status")
    private String status;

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
