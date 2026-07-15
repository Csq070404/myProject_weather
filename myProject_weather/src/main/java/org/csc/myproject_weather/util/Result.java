package org.csc.myproject_weather.util;
import lombok.Data;

@Data
public class Result<T> {
    private Integer code;
    private String msg;
    private T data;
}