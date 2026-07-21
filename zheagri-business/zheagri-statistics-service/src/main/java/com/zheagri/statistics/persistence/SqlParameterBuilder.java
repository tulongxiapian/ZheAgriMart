package com.zheagri.statistics.persistence;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 有序 SQL 参数构建器。
 *
 * 用于给动态 SQL 按占位符顺序组装参数，不承载接口请求体语义。
 */
public class SqlParameterBuilder
{
    private final List<Object> values = new ArrayList<>();

    public void setString(int index, String value)
    {
        set(index, value);
    }

    public void setLong(int index, long value)
    {
        set(index, value);
    }

    public void setInt(int index, int value)
    {
        set(index, value);
    }

    public void setBigDecimal(int index, BigDecimal value)
    {
        set(index, value);
    }

    public void setObject(int index, Object value)
    {
        set(index, value);
    }

    public Object[] toArray()
    {
        return values.toArray();
    }

    private void set(int index, Object value)
    {
        while (values.size() < index)
        {
            values.add(null);
        }
        values.set(index - 1, value);
    }
}
