package org.csc.myproject_weather.entity.db;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("weather_cache")
public class WeatherCache {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String cityName;
    private Integer tempNow;
    private Integer tempMax;
    private Integer tempMin;
    private String weatherDesc;
    private String airQuality;
    private LocalDateTime cacheTime;
}