package com.zheagri.stock.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_inventory_log.
 */
@Data
@TableName("za_inventory_log")
public class InventoryLog
{

    @TableId("log_id")
    private Long logId;

    @TableField("inventory_id")
    private Long inventoryId;

    @TableField("sku_id")
    private Long skuId;

    @TableField("change_type")
    private String changeType;

    @TableField("change_qty")
    private Integer changeQty;

    @TableField("before_qty")
    private Integer beforeQty;

    @TableField("after_qty")
    private Integer afterQty;

    @TableField("business_no")
    private String businessNo;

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
