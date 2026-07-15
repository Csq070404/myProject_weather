package org.csc.myproject_weather.service;
import org.csc.myproject_weather.vo.WeatherNowVO;

public interface WeatherService {
    WeatherNowVO getWeatherByCity(String cityName);
    void clearCache(String cityName);
    // 清空整张缓存表
    void clearAllCache();
}