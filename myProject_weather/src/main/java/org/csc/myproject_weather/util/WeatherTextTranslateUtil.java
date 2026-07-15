package org.csc.myproject_weather.util;

import java.util.HashMap;
import java.util.Map;

/**
 * 天气文本翻译工具类
 * 和风天气 API 即使添加 lang=zh，部分场景（如某些海外城市）仍可能返回外语。
 * 此工具做兜底翻译，将外文天气描述统一转为中文。
 */
public class WeatherTextTranslateUtil {

    private static final Map<String, String> TRANS_MAP;

    static {
        TRANS_MAP = new HashMap<>();

        // ===== 英文 =====
        TRANS_MAP.put("Clear", "晴");
        TRANS_MAP.put("Sunny", "晴");
        TRANS_MAP.put("Hot", "炎热");
        TRANS_MAP.put("Cold", "寒冷");
        TRANS_MAP.put("Partly Cloudy", "多云");
        TRANS_MAP.put("Partly cloudy", "多云");
        TRANS_MAP.put("Cloudy", "多云");
        TRANS_MAP.put("Overcast", "阴");
        TRANS_MAP.put("Light rain", "小雨");
        TRANS_MAP.put("Moderate rain", "中雨");
        TRANS_MAP.put("Heavy rain", "大雨");
        TRANS_MAP.put("Storm", "暴雨");
        TRANS_MAP.put("Heavy storm", "大暴雨");
        TRANS_MAP.put("Severe storm", "特大暴雨");
        TRANS_MAP.put("Thunderstorm", "雷阵雨");
        TRANS_MAP.put("Thundershower", "雷阵雨");
        TRANS_MAP.put("Light rain with snow", "雨夹雪");
        TRANS_MAP.put("Showers", "阵雨");
        TRANS_MAP.put("Rain", "雨");
        TRANS_MAP.put("Drizzle", "毛毛雨");
        TRANS_MAP.put("Light snow", "小雪");
        TRANS_MAP.put("Moderate snow", "中雪");
        TRANS_MAP.put("Heavy snow", "大雪");
        TRANS_MAP.put("Blizzard", "暴雪");
        TRANS_MAP.put("Sleet", "雨夹雪");
        TRANS_MAP.put("Snow", "雪");
        TRANS_MAP.put("Foggy", "雾");
        TRANS_MAP.put("Fog", "雾");
        TRANS_MAP.put("Haze", "霾");
        TRANS_MAP.put("Dust", "浮尘");
        TRANS_MAP.put("Sandstorm", "沙尘暴");
        TRANS_MAP.put("Mist", "薄雾");
        TRANS_MAP.put("Freezing rain", "冻雨");
        TRANS_MAP.put("Unknown", "未知");

        // ===== 法文 =====
        TRANS_MAP.put("Ensoleille", "晴");
        TRANS_MAP.put("Ensoleillé", "晴");
        TRANS_MAP.put("Clair", "晴");
        TRANS_MAP.put("Chaud", "晴");
        TRANS_MAP.put("Nuageux", "多云");
        TRANS_MAP.put("Quelques nuages", "多云");
        TRANS_MAP.put("Partiellement nuageux", "多云");
        TRANS_MAP.put("Couvert", "阴");
        TRANS_MAP.put("Pluie", "雨");
        TRANS_MAP.put("Pluie legere", "小雨");
        TRANS_MAP.put("Pluie forte", "大雨");
        TRANS_MAP.put("Averses", "阵雨");
        TRANS_MAP.put("Orage", "雷阵雨");
        TRANS_MAP.put("Orages", "雷阵雨");
        TRANS_MAP.put("Neige", "雪");
        TRANS_MAP.put("Neige legere", "小雪");
        TRANS_MAP.put("Neige forte", "大雪");
        TRANS_MAP.put("Brouillard", "雾");
        TRANS_MAP.put("Brume", "薄雾");
        TRANS_MAP.put("Brouillard givrant", "冻雨");
        TRANS_MAP.put("Verglas", "冻雨");
        TRANS_MAP.put("Grele", "冰雹");
        TRANS_MAP.put("Tempete", "暴风雨");

        // ===== 葡萄牙语 =====
        TRANS_MAP.put("Claro", "晴");
        TRANS_MAP.put("Ensolarado", "晴");
        TRANS_MAP.put("Nublado", "多云");
        TRANS_MAP.put("Parcialmente nublado", "多云");
        TRANS_MAP.put("Poucas nuvens", "少云");
        TRANS_MAP.put("Chuva", "雨");
        TRANS_MAP.put("Chuva leve", "小雨");
        TRANS_MAP.put("Chuva forte", "大雨");
        TRANS_MAP.put("Chuva de banho", "阵雨");
        TRANS_MAP.put("Pancadas", "阵雨");
        TRANS_MAP.put("Neve", "雪");
        TRANS_MAP.put("Neve leve", "小雪");
        TRANS_MAP.put("Neve forte", "大雪");
        TRANS_MAP.put("Neblina", "雾");
        TRANS_MAP.put("Enevoado", "雾");
        TRANS_MAP.put("Trovoada", "雷阵雨");
        TRANS_MAP.put("Granizo", "冰雹");
        TRANS_MAP.put("Tempestade", "暴风雨");

        // ===== 俄语 =====
        TRANS_MAP.put("Солнечно", "晴");
        TRANS_MAP.put("Облачный", "多云");
        TRANS_MAP.put("Облачно", "多云");
        TRANS_MAP.put("Частично облачно", "多云");
        TRANS_MAP.put("Мало Облаков", "少云");
        TRANS_MAP.put("Пасмурно", "阴");
        TRANS_MAP.put("Дождь", "雨");
        TRANS_MAP.put("Небольшой дождь", "小雨");
        TRANS_MAP.put("Сильный дождь", "大雨");
        TRANS_MAP.put("Дождевой душ", "阵雨");
        TRANS_MAP.put("Снег", "雪");
        TRANS_MAP.put("Небольшой снег", "小雪");
        TRANS_MAP.put("Сильный снег", "大雪");
        TRANS_MAP.put("Гроза", "雷阵雨");
        TRANS_MAP.put("Грозовой шторм", "雷暴");
        TRANS_MAP.put("Туман", "雾");
        TRANS_MAP.put("Мгла", "霾");
        TRANS_MAP.put("Пыльная буря", "沙尘暴");
        TRANS_MAP.put("Гололед", "冻雨");
        TRANS_MAP.put("Метель", "暴风雪");

        // ===== 西班牙语 =====
        TRANS_MAP.put("Despejado", "晴");
        TRANS_MAP.put("Soleado", "晴");
        TRANS_MAP.put("Nublado", "多云");
        TRANS_MAP.put("Parcialmente nublado", "多云");
        TRANS_MAP.put("Algunas nubes", "少云");
        TRANS_MAP.put("Cubierto", "阴");
        TRANS_MAP.put("Lluvia", "雨");
        TRANS_MAP.put("Lluvia ligera", "小雨");
        TRANS_MAP.put("Lluvia fuerte", "大雨");
        TRANS_MAP.put("Chubascos", "阵雨");
        TRANS_MAP.put("Nieve", "雪");
        TRANS_MAP.put("Nieve ligera", "小雪");
        TRANS_MAP.put("Nieve fuerte", "大雪");
        TRANS_MAP.put("Niebla", "雾");
        TRANS_MAP.put("Neblina", "薄雾");
        TRANS_MAP.put("Tormenta", "雷阵雨");
        TRANS_MAP.put("Granizo", "冰雹");
        TRANS_MAP.put("Tormenta de nieve", "暴风雪");
        TRANS_MAP.put("Calima", "霾");
        TRANS_MAP.put("Polvo", "浮尘");
    }

    /**
     * 外文天气文本转中文兜底翻译
     * @param rawText 接口返回原始外文文字
     * @return 匹配中文，无匹配则返回原文（已经是中文则直接返回）
     */
    public static String translate(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return "未知";
        }
        return TRANS_MAP.getOrDefault(rawText.trim(), rawText);
    }
}
