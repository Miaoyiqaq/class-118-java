package org.example.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.blog.dataobject.BlogInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BlogMapper extends BaseMapper<BlogInfo> {
}
