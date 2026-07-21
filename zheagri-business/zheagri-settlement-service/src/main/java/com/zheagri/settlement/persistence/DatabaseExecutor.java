package com.zheagri.settlement.persistence;

import com.zheagri.settlement.mapper.SettlementBillMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * 动态 SQL 数据库执行器。
 *
 * 该类只负责通过本微服务的 MyBatis Mapper 执行 SQL，
 * 不是 Controller 的 POST 请求参数对象。
 */
@Component
public class DatabaseExecutor
{
    private final SettlementBillMapper mapper;

    public DatabaseExecutor(SettlementBillMapper mapper)
    {
        this.mapper = mapper;
    }

    public List<Map<String, Object>> queryForList(String sql, Object... args)
    {
        return mapper.selectMaps(sql, args == null ? new Object[0] : args);
    }

    public <T> List<T> queryForList(String sql, Class<T> elementType, Object... args)
    {
        return mapper.selectObjects(sql, args == null ? new Object[0] : args).stream().map(value -> cast(value, elementType)).toList();
    }

    public <T> T queryForObject(String sql, Class<T> requiredType, Object... args)
    {
        List<Object> rows = mapper.selectObjects(sql, args == null ? new Object[0] : args);
        return rows.isEmpty() ? null : cast(rows.get(0), requiredType);
    }

    public int update(String sql, Object... args)
    {
        return mapper.updateSql(sql, args == null ? new Object[0] : args);
    }

    public long insert(String sql, Object... args)
    {
        GeneratedKeyHolder id = new GeneratedKeyHolder();
        mapper.insertSql(sql, args == null ? new Object[0] : args, id);
        return id.getValue() == null ? 0L : id.getValue();
    }

    @SuppressWarnings("unchecked")
    private <T> T cast(Object value, Class<T> type)
    {
        if (value == null)
        {
            return null;
        }
        if (type.isInstance(value))
        {
            return (T) value;
        }
        if (type == Long.class)
        {
            return (T) Long.valueOf(String.valueOf(value));
        }
        if (type == Integer.class)
        {
            return (T) Integer.valueOf(String.valueOf(value));
        }
        if (type == BigDecimal.class)
        {
            return (T) new BigDecimal(String.valueOf(value));
        }
        if (type == String.class)
        {
            return (T) String.valueOf(value);
        }
        return (T) value;
    }
}
