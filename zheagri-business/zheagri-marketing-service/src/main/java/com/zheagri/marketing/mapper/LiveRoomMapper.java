package com.zheagri.marketing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.marketing.domain.LiveRoom;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for LiveRoom.
 */
public interface LiveRoomMapper extends BaseMapper<LiveRoom>
{
    List<LiveRoom> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
