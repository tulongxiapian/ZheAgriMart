package com.zheagri.product.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_product_certification.
 */
@Data
@TableName("za_product_certification")
public class ProductCertification
{

    @TableId("cert_id")
    private Long certId;

    @TableField("product_id")
    private Long productId;

    @TableField("cert_name")
    private String certName;

    @TableField("cert_no")
    private String certNo;

    @TableField("file_url")
    private String fileUrl;

    @TableField("issue_org")
    private String issueOrg;

    @TableField("issue_date")
    private LocalDate issueDate;

    @TableField("expire_date")
    private LocalDate expireDate;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_deleted")
    private Integer isDeleted;
}
