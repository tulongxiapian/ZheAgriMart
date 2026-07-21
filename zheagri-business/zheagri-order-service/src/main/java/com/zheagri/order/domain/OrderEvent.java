package com.zheagri.order.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_order_event.
 */
@Data
@TableName("za_order_event")
public class OrderEvent
{

    @TableId("event_id")
    private Long eventId;

    @TableField("event_type")
    private String eventType;

    @TableField("biz_no")
    private String bizNo;

    @TableField("payload")
    private String payload;

    @TableField("send_status")
    private String sendStatus;

    @TableField("retry_count")
    private Integer retryCount;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_deleted")
    private Integer isDeleted;
}
