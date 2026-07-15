package org.csc.myproject_weather.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.csc.myproject_weather.entity.db.WeatherCache;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WeatherCacheMapper extends BaseMapper<WeatherCache> {
}