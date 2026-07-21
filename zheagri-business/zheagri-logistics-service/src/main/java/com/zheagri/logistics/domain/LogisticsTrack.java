package com.zheagri.logistics.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_logistics_track.
 */
@Data
@TableName("za_logistics_track")
public class LogisticsTrack
{

    @TableId("track_id")
    private Long trackId;

    @TableField("logistics_id")
    private Long logisticsId;

    @TableField("tracking_no")
    private String trackingNo;

    @TableField("track_status")
    private String trackStatus;

    @TableField("track_content")
    private String trackContent;

    @TableField("track_time")
    private LocalDateTime trackTime;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_deleted")
    private Integer isDeleted;
}
