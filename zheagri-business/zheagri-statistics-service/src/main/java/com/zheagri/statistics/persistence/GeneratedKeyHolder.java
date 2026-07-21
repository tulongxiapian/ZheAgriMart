package com.zheagri.statistics.persistence;

import lombok.Data;

/**
 * 接收 MyBatis 新增语句返回的自增主键。
 */
@Data
public class GeneratedKeyHolder
{
    private Long value;
}
