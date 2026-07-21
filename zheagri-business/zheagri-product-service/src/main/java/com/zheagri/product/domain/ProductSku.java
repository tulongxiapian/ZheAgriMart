package com.zheagri.product.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_product_sku.
 */
@Data
@TableName("za_product_sku")
public class ProductSku
{

    @TableId("sku_id")
    private Long skuId;

    @TableField("product_id")
    private Long productId;

    @TableField("sku_name")
    private String skuName;

    @TableField("sku_code")
    private String skuCode;

    @TableField("spec_json")
    private String specJson;

    @TableField("image_url")
    private String imageUrl;

    @TableField("price")
    private BigDecimal price;

    @TableField("market_price")
    private BigDecimal marketPrice;

    @TableField("weight")
    private BigDecimal weight;

    @TableField("status")
    private String status;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_deleted")
    private Integer isDeleted;
}
