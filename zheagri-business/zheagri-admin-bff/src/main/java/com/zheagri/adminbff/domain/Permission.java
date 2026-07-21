package com.zheagri.adminbff.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Entity for zheagri_account.za_permission.
 */
@Data
@TableName("zheagri_account.za_permission")
public class Permission
{

    @TableId("permission_id")
    private Long permissionId;

    @TableField("parent_id")
    private Long parentId;

    @TableField("permission_code")
    private String permissionCode;

    @TableField("permission_name")
    private String permissionName;

    @TableField("resource_type")
    private String resourceType;

    @TableField("resource_path")
    private String resourcePath;

    @TableField("request_method")
    private String requestMethod;

    @TableField("sort")
    private Integer sort;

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
