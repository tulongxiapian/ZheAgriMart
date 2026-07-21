package com.zheagri.trace.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.trace.domain.TraceNode;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for TraceNode.
 */
public interface TraceNodeMapper extends BaseMapper<TraceNode>
{
    List<TraceNode> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
