package com.zheagri.trace.domain;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity for za_trace_batch.
 */
@Data
@TableName("za_trace_batch")
public class TraceBatch
{
    @TableId("trace_batch_id")
    private Long traceBatchId;

    private String batchNo;

    private Long sellerId;

    private Long baseId;

    private Long productId;

    private Long skuId;

    private LocalDate productionDate;

    private LocalDate expireDate;

    private String traceCode;

    private String status;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    private Integer isDeleted;

}
