package org.csc.myproject_weather.controller;

import org.csc.myproject_weather.service.WeatherService;
import org.csc.myproject_weather.util.Result;
import org.csc.myproject_weather.util.ResultUtil;
import org.csc.myproject_weather.util.WeatherTextTranslateUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import javax.annotation.Resource;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/weather")
public class WeatherController {

    @Value("${weather.qweather-key}")
    private String qweatherKey;

    @Value("${weather.qweather-domain}")
    private String qweatherDomain;

    @Resource
    private RestTemplate restTemplate;

    @Resource
    private WeatherService weatherService;

    @GetMapping("/test")
    public String test() {
        return "KEY:" + qweatherKey + " DOMAIN:" + qweatherDomain;
    }

    // 3天预报接口
    @GetMapping("/3d")
    public Map<String, Object> get3dWeather(@RequestParam(required = false, defaultValue = "") String cityName) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 使用 UriComponentsBuilder 构建URI，避免RestTemplate对中文双重编码
            URI cityUri = UriComponentsBuilder.fromHttpUrl(qweatherDomain + "/geo/v2/city/lookup")
                    .queryParam("location", cityName)
                    .queryParam("key", qweatherKey)
                    .queryParam("lang", "zh")
                    .build()
                    .encode()
                    .toUri();
            System.out.println("[3d城市查询URL] " + cityUri);
            Map<String, Object> cityResp = restTemplate.getForObject(cityUri, Map.class);
            List<Map<String, Object>> locList = (List) cityResp.get("location");
            if (locList == null || locList.isEmpty()) {
                result.put("code", 500);
                result.put("msg", "未找到城市：" + cityName);
                return result;
            }
            Map<String, Object> cityInfo = locList.get(0);
            String cid = cityInfo.get("id").toString();
            String stdCityName3d = cityInfo.containsKey("name") ? cityInfo.get("name").toString() : cityName;

            URI nowUri = UriComponentsBuilder.fromHttpUrl(qweatherDomain + "/v7/weather/now")
                    .queryParam("location", cid)
                    .queryParam("key", qweatherKey)
                    .queryParam("lang", "zh")
                    .build()
                    .encode()
                    .toUri();
            Map<String, Object> nowResp = restTemplate.getForObject(nowUri, Map.class);
            Map<String, Object> nowData = (Map<String, Object>) nowResp.get("now");
            if (nowData != null && nowData.containsKey("text")) {
                nowData.put("text", WeatherTextTranslateUtil.translate(nowData.get("text").toString()));
            }

            URI weatherUri = UriComponentsBuilder.fromHttpUrl(qweatherDomain + "/v7/weather/3d")
                    .queryParam("location", cid)
                    .queryParam("key", qweatherKey)
                    .queryParam("lang", "zh")
                    .build()
                    .encode()
                    .toUri();
            Map<String, Object> weatherData = restTemplate.getForObject(weatherUri, Map.class);
            translateDailyArray(weatherData);
            weatherData.put("now", nowData);
            weatherData.put("cityName", stdCityName3d);
            weatherData.put("lon", cityInfo.get("lon"));
            weatherData.put("lat", cityInfo.get("lat"));

            // 调用和风空气质量接口
            try {
                URI aqiUri = UriComponentsBuilder.fromHttpUrl(qweatherDomain + "/v7/air/now")
                        .queryParam("location", cid)
                        .queryParam("key", qweatherKey)
                        .queryParam("lang", "zh")
                        .build()
                        .encode()
                        .toUri();
                System.out.println("[AQI-3d请求URL] " + aqiUri);
                Map<String, Object> aqiResp = restTemplate.getForObject(aqiUri, Map.class);
                if (aqiResp != null) {
                    String aqiCode = aqiResp.get("code") != null ? aqiResp.get("code").toString() : "";
                    if ("200".equals(aqiCode)) {
                        Map<String, Object> aqiNow = (Map<String, Object>) aqiResp.get("now");
                        if (aqiNow != null) {
                            weatherData.put("aqi", aqiNow);
                        }
                    }
                }
            } catch (Exception aqiEx) {
                System.out.println("[AQI-3d] 接口异常：" + aqiEx.getMessage());
            }

            result.put("code", 200);
            result.put("msg", "ok");
            result.put("data", weatherData);
            return result;
        } catch (HttpClientErrorException e) {
            System.out.println("[3d] 第三方接口异常: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
            result.put("code", 500);
            result.put("msg", "第三方接口异常：" + e.getStatusCode().value());
        } catch (Exception e) {
            System.out.println("[3d] 异常: " + e.getClass().getName() + " - " + e.getMessage());
            result.put("code", 500);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    // 7天预报接口
    @GetMapping("/7d")
    public Map<String, Object> get7dWeather(@RequestParam(required = false, defaultValue = "") String cityName) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 使用 UriComponentsBuilder 构建URI，避免RestTemplate对中文双重编码
            URI cityUri = UriComponentsBuilder.fromHttpUrl(qweatherDomain + "/geo/v2/city/lookup")
                    .queryParam("location", cityName)
                    .queryParam("key", qweatherKey)
                    .queryParam("lang", "zh")
                    .build()
                    .encode()
                    .toUri();
            System.out.println("[7d城市查询URL] " + cityUri);
            Map<String, Object> cityResp = restTemplate.getForObject(cityUri, Map.class);
            List<Map<String, Object>> locList = (List) cityResp.get("location");
            if (locList == null || locList.isEmpty()) {
                result.put("code", 500);
                result.put("msg", "未找到城市：" + cityName);
                return result;
            }
            Map<String, Object> cityInfo = locList.get(0);
            String cid = cityInfo.get("id").toString();
            String lon = cityInfo.get("lon").toString();
            String lat = cityInfo.get("lat").toString();
            String stdCityName = cityInfo.containsKey("name") ? cityInfo.get("name").toString() : cityName;
            System.out.println("[7d] 城市查询成功: name=" + stdCityName + " cid=" + cid + " lon=" + lon + " lat=" + lat);

            URI nowUri = UriComponentsBuilder.fromHttpUrl(qweatherDomain + "/v7/weather/now")
                    .queryParam("location", cid)
                    .queryParam("key", qweatherKey)
                    .queryParam("lang", "zh")
                    .build()
                    .encode()
                    .toUri();
            Map<String, Object> nowResp = restTemplate.getForObject(nowUri, Map.class);
            Map<String, Object> nowData = (Map<String, Object>) nowResp.get("now");
            if (nowData != null && nowData.containsKey("text")) {
                nowData.put("text", WeatherTextTranslateUtil.translate(nowData.get("text").toString()));
            }

            URI weatherUri = UriComponentsBuilder.fromHttpUrl(qweatherDomain + "/v7/weather/7d")
                    .queryParam("location", cid)
                    .queryParam("key", qweatherKey)
                    .queryParam("lang", "zh")
                    .build()
                    .encode()
                    .toUri();
            Map<String, Object> weatherData = restTemplate.getForObject(weatherUri, Map.class);
            weatherData.put("now", nowData);

            translateDailyArray(weatherData);

            weatherData.put("cityName", stdCityName);
            weatherData.put("lon", lon);
            weatherData.put("lat", lat);

            // 调用和风空气质量接口
            try {
                URI aqiUri = UriComponentsBuilder.fromHttpUrl(qweatherDomain + "/v7/air/now")
                        .queryParam("location", cid)
                        .queryParam("key", qweatherKey)
                        .queryParam("lang", "zh")
                        .build()
                        .encode()
                        .toUri();
                System.out.println("[AQI请求URL] " + aqiUri);
                Map<String, Object> aqiResp = restTemplate.getForObject(aqiUri, Map.class);
                if (aqiResp != null) {
                    String aqiCode = aqiResp.get("code") != null ? aqiResp.get("code").toString() : "";
                    if ("200".equals(aqiCode)) {
                        Map<String, Object> aqiNow = (Map<String, Object>) aqiResp.get("now");
                        if (aqiNow != null) {
                            weatherData.put("aqi", aqiNow);
                        }
                    } else {
                        System.out.println("[AQI] 接口返回非200: code=" + aqiCode);
                    }
                }
            } catch (Exception aqiEx) {
                System.out.println("[AQI] 接口异常（不影响天气数据）：" + aqiEx.getClass().getName() + " - " + aqiEx.getMessage());
            }

            result.put("code", 200);
            result.put("msg", "ok");
            result.put("data", weatherData);
            return result;
        } catch (HttpClientErrorException e) {
            System.out.println("[7d] 第三方接口异常: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
            result.put("code", 500);
            result.put("msg", "第三方接口异常：" + e.getStatusCode().value());
        } catch (Exception e) {
            System.out.println("[7d] 异常: " + e.getClass().getName() + " - " + e.getMessage());
            result.put("code", 500);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    // 清空单个城市缓存接口
    @GetMapping("/clearCache")
    public Result<?> clearCityCache(@RequestParam String cityName) {
        weatherService.clearCache(cityName);
        return ResultUtil.success(cityName + "缓存已清空");
    }

    // 一键清空全部城市缓存
    @GetMapping("/clearAllCache")
    public Result<?> clearAllCache() {
        weatherService.clearAllCache();
        return ResultUtil.success("全部城市天气缓存已清空");
    }

    /**
     * 翻译 daily 数组中每条的 textDay / textNight 字段
     * 兜底处理：即使和风天气添加了 lang=zh，部分场景仍可能返回外语
     */
    @SuppressWarnings("unchecked")
    private void translateDailyArray(Map<String, Object> weatherData) {
        if (weatherData == null) return;
        List<Map<String, Object>> dailyArr = (List<Map<String, Object>>) weatherData.get("daily");
        if (dailyArr == null) return;
        for (Map<String, Object> day : dailyArr) {
            if (day.containsKey("textDay")) {
                day.put("textDay", WeatherTextTranslateUtil.translate(day.get("textDay").toString()));
            }
            if (day.containsKey("textNight")) {
                day.put("textNight", WeatherTextTranslateUtil.translate(day.get("textNight").toString()));
            }
        }
        weatherData.put("daily", dailyArr);
    }
}
