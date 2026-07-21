package com.zheagri.stock.domain;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * Entity for za_inventory.
 */
@Data
@TableName("za_inventory")
public class Inventory
{
    @TableId("inventory_id")
    private Long inventoryId;

    private Long productId;

    private Long skuId;

    private Long sellerId;

    private String batchNo;

    private Integer stockQty;

    private Integer lockedQty;

    private Integer warningQty;

    private String warehouseName;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    private Integer isDeleted;

}
