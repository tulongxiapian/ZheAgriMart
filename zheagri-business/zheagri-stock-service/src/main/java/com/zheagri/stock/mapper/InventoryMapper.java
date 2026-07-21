package com.zheagri.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.stock.domain.Inventory;
import com.zheagri.stock.persistence.GeneratedKeyHolder;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.UpdateProvider;

/**
 * Mapper for za_inventory.
 */
public interface InventoryMapper extends BaseMapper<Inventory>
{
    List<Map<String, Object>> selectInventoryList(@Param("params") Map<String, String> params,
                                                  @Param("offset") long offset,
                                                  @Param("pageSize") int pageSize);

    Long countInventoryList(@Param("params") Map<String, String> params);

    Map<String, Object> selectInventoryDetail(@Param("id") Long id);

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