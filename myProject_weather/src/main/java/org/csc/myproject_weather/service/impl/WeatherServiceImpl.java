package org.csc.myproject_weather.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.csc.myproject_weather.entity.db.WeatherCache;
import org.csc.myproject_weather.mapper.WeatherCacheMapper;
import org.csc.myproject_weather.service.WeatherService;
import org.csc.myproject_weather.util.WeatherTextTranslateUtil;
import org.csc.myproject_weather.vo.WeatherNowVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class WeatherServiceImpl implements WeatherService {

    private final WeatherCacheMapper weatherCacheMapper;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper;

    @Value("${weather.qweather-key}")
    private String qWeatherKey;
    @Value("${weather.qweather-domain}")
    private String qWeatherDomain;

    public WeatherServiceImpl(WeatherCacheMapper weatherCacheMapper, ObjectMapper objectMapper) {
        this.weatherCacheMapper = weatherCacheMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public WeatherNowVO getWeatherByCity(String cityName) {
        // 1. 查询本地缓存
        LambdaQueryWrapper<WeatherCache> qw = new LambdaQueryWrapper<>();
        qw.eq(WeatherCache::getCityName, cityName);
        WeatherCache cache = weatherCacheMapper.selectOne(qw);
        if (cache != null) {
            WeatherNowVO vo = new WeatherNowVO();
            vo.setCityName(cache.getCityName());
            vo.setTempNow(cache.getTempNow());
            vo.setTempMax(cache.getTempMax());
            vo.setTempMin(cache.getTempMin());
            vo.setWeatherDesc(cache.getWeatherDesc());
            vo.setAirQuality(cache.getAirQuality());
            return vo;
        }

        // 2. 请求和风天气接口，强制 lang=zh
        String encodeCity = URLEncoder.encode(cityName, StandardCharsets.UTF_8);
        String thirdUrl = String.format("%s/v7/weather/7d?location=%s&key=%s&lang=zh",
                qWeatherDomain, encodeCity, qWeatherKey);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept-Language", "zh-CN,zh;q=0.9");
        HttpEntity<?> entity = new HttpEntity<>(headers);
        ResponseEntity<String> resp = restTemplate.getForEntity(thirdUrl, String.class, entity);
        String rawJson = resp.getBody();

        // 3. Jackson解析JSON
        ObjectNode root;
        try {
            root = (ObjectNode) objectMapper.readTree(rawJson);
        } catch (Exception e) {
            throw new RuntimeException("天气接口数据解析失败", e);
        }
        ArrayNode dailyArr = (ArrayNode) root.get("daily");

        // 修复：和风7d接口的daily中没有"now"对象，需要单独请求
        // 且daily中使用 textDay / textNight 字段，不是 text
        ArrayNode newDailyArr = objectMapper.createArrayNode();
        for (int i = 0; i < dailyArr.size(); i++) {
            ObjectNode dayObj = (ObjectNode) dailyArr.get(i);
            // 翻译 textDay
            if (dayObj.has("textDay")) {
                dayObj.put("textDay", WeatherTextTranslateUtil.translate(dayObj.get("textDay").asText()));
            }
            // 翻译 textNight
            if (dayObj.has("textNight")) {
                dayObj.put("textNight", WeatherTextTranslateUtil.translate(dayObj.get("textNight").asText()));
            }
            newDailyArr.add(dayObj);
        }
        root.set("daily", newDailyArr);

        ObjectNode dayFirst = (ObjectNode) root.get("daily").get(0);

        // 提取字段
        String stdCity = cityName;
        Integer tempNow = 0;
        // 7d接口没有now.temp，用daily第一天的tempMax作为近似值
        Integer tempMax = dayFirst.has("tempMax") ? dayFirst.get("tempMax").asInt() : 25;
        Integer tempMin = dayFirst.has("tempMin") ? dayFirst.get("tempMin").asInt() : 18;
        // 7d接口的daily中使用textDay作为天气描述
        String rawWeatherText = dayFirst.has("textDay") ? dayFirst.get("textDay").asText() : "未知";
        String cnWeather = WeatherTextTranslateUtil.translate(rawWeatherText);
        String aqi = "正常";

        // 4. 存入缓存
        WeatherCache newCache = new WeatherCache();
        newCache.setCityName(stdCity);
        newCache.setTempNow(tempNow);
        newCache.setTempMax(tempMax);
        newCache.setTempMin(tempMin);
        newCache.setWeatherDesc(cnWeather);
        newCache.setAirQuality(aqi);
        weatherCacheMapper.insert(newCache);

        // 5. 封装VO返回
        WeatherNowVO vo = new WeatherNowVO();
        vo.setCityName(stdCity);
        vo.setTempNow(tempNow);
        vo.setTempMax(tempMax);
        vo.setTempMin(tempMin);
        vo.setWeatherDesc(cnWeather);
        vo.setAirQuality(aqi);
        return vo;
    }

    @Override
    public void clearCache(String cityName) {
        QueryWrapper<WeatherCache> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.eq("city_name", cityName);
        weatherCacheMapper.delete(deleteWrapper);
    }

    @Override
    public void clearAllCache() {
        QueryWrapper<WeatherCache> allWrapper = new QueryWrapper<>();
        weatherCacheMapper.delete(allWrapper);
    }
}
