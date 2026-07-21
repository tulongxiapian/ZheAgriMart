package com.zheagri.shopbff.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 商城 BFF 查询商品表时使用的 MyBatis-Plus 实体。
 */
@Data
@TableName("zheagri_product.za_product")
public class ShopProductQuery
{
    @TableId("product_id")
    private Long productId;

    private Long sellerId;

    private Long categoryId;

    private String productName;

    private String subtitle;

    private String mainImage;

    private String originProvince;

    private String originCity;

    private String originDistrict;

    private String originDetail;

    private String unit;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;

    private Integer saleCount;

    private String traceEnabled;

    private String auditStatus;

    private String status;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    private Integer isDeleted;
}