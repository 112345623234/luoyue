package org.example.mapper.errand;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.errand.entity.RunnerApplicationEntity;

@Mapper
public interface RunnerApplicationMapper extends BaseMapper<RunnerApplicationEntity> {
}
