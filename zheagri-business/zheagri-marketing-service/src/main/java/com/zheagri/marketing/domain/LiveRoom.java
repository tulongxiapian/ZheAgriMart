package com.zheagri.marketing.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for za_live_room.
 */
@Data
@TableName("za_live_room")
public class LiveRoom
{

    @TableId("live_room_id")
    private Long liveRoomId;

    @TableField("seller_id")
    private Long sellerId;

    @TableField("room_title")
    private String roomTitle;

    @TableField("cover_url")
    private String coverUrl;

    @TableField("live_url")
    private String liveUrl;

    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField("end_time")
    private LocalDateTime endTime;

    @TableField("status")
    private String status;

    @TableField("remark")
    private String remark;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_deleted")
    private Integer isDeleted;
}
