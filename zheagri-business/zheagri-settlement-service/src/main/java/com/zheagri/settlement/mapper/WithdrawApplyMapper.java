package com.zheagri.settlement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.settlement.domain.WithdrawApply;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for WithdrawApply.
 */
public interface WithdrawApplyMapper extends BaseMapper<WithdrawApply>
{
    List<WithdrawApply> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);
}
