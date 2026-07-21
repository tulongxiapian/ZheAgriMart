package com.zheagri.supplier.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_seller_certification.
 */
@Data
@TableName("za_seller_certification")
public class SellerCertification
{

    @TableId("cert_id")
    private Long certId;

    @TableField("seller_id")
    private Long sellerId;

    @TableField("cert_type")
    private String certType;

    @TableField("cert_name")
    private String certName;

    @TableField("cert_no")
    private String certNo;

    @TableField("file_url")
    private String fileUrl;

    @TableField("audit_status")
    private String auditStatus;

    @TableField("audit_remark")
    private String auditRemark;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_deleted")
    private Integer isDeleted;
}
