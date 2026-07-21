package com.zheagri.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.order.domain.Order;
import com.zheagri.order.persistence.GeneratedKeyHolder;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.UpdateProvider;

/**
 * Mapper for za_order.
 */
public interface OrderMapper extends BaseMapper<Order>
{
    @SelectProvider(type = MpSqlProvider.class, method = "sql")
    List<Map<String, Object>> selectMaps(@Param("sql") String sql, @Param("params") Object[] params);

    @SelectProvider(type = MpSqlProvider.class, method = "sql")
    List<Object> selectObjects(@Param("sql") String sql, @Param("params") Object[] params);

    @UpdateProvider(type = MpSqlProvider.class, method = "sql")
    int updateSql(@Param("sql") String sql, @Param("params") Object[] params);

    @InsertProvider(type = MpSqlProvider.class, method = "sql")
    @Options(useGeneratedKeys = true, keyProperty = "id.value")
    int insertSql(@Param("sql") String sql, @Param("params") Object[] params, @Param("id") GeneratedKeyHolder id);
}