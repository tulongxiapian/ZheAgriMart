package com.zheagri.trace.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_trace_node.
 */
@Data
@TableName("za_trace_node")
public class TraceNode
{

    @TableId("trace_node_id")
    private Long traceNodeId;

    @TableField("trace_batch_id")
    private Long traceBatchId;

    @TableField("node_type")
    private String nodeType;

    @TableField("node_title")
    private String nodeTitle;

    @TableField("node_content")
    private String nodeContent;

    @TableField("operator_name")
    private String operatorName;

    @TableField("image_urls")
    private String imageUrls;

    @TableField("occur_time")
    private LocalDateTime occurTime;

    @TableField("sort")
    private Integer sort;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_deleted")
    private Integer isDeleted;
}
