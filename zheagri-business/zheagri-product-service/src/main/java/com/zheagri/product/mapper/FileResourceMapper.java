package com.zheagri.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zheagri.product.domain.FileResource;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper for FileResource.
 */
public interface FileResourceMapper extends BaseMapper<FileResource>
{
    List<FileResource> selectActiveList(@Param("keyword") String keyword, @Param("params") Map<String, String> params);

    FileResource selectActiveById(@Param("fileId") Long fileId);

    int insertResource(FileResource resource);

    int updateResource(FileResource resource);

    int softDeleteById(@Param("fileId") Long fileId);
}
