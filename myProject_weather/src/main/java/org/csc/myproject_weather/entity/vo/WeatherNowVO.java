package org.csc.myproject_weather.vo;
import lombok.Data;

@Data
public class WeatherNowVO {
    private String cityName;
    private Integer tempNow;
    private Integer tempMax;
    private Integer tempMin;
    private String weatherDesc;
    private String airQuality;
}