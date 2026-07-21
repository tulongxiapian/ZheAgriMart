package com.zheagri.mobilebff.domain;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity for za_product.
 */
@Data
@TableName("zheagri_product.za_product")
public class Product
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
