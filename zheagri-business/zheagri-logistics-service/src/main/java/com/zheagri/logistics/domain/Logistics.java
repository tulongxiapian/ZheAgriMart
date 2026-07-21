package com.zheagri.logistics.domain;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * Entity for za_logistics.
 */
@Data
@TableName("za_logistics")
public class Logistics
{
    @TableId("logistics_id")
    private Long logisticsId;

    private Long orderId;

    private String orderNo;

    private String companyCode;

    private String companyName;

    private String trackingNo;

    private String coldChain;

    private String status;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    private Integer isDeleted;

}
